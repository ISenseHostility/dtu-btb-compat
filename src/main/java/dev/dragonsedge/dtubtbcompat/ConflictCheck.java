package dev.dragonsedge.dtubtbcompat;

import static org.objectweb.asm.Opcodes.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.fml.loading.moddiscovery.ModFileParser;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Decides, once, whether to step in: only when both mods are installed, both still put a
 * {@code @Redirect} on the same call, and Beyond the Bond's handler is the one this version
 * knows how to replace. It reads the two mods' mixin classes straight from their jars, before
 * Mixin applies anything.
 */
public final class ConflictCheck {
    public static final Logger LOGGER = LoggerFactory.getLogger("DTU x BtB Compat");

    /** The call both mods redirect, in {@code FaunaBase.travelTimed(Vec3)}. */
    public static final String QTE_CALL = "Lnet/magister/liberanimalium/chassis/FaunaBase;isQteActive()Z";
    private static final String TRAVEL_TIMED = "travelTimed";
    private static final String REDIRECT = "Lorg/spongepowered/asm/mixin/injection/Redirect;";

    private static final String BEYOND_THE_BOND = "beyondthebond";
    private static final String DRAGGLE_TAIL_UTILS = "draggletailutils";

    private static final String FAUNA_BASE = "net/magister/liberanimalium/chassis/FaunaBase";
    private static final String DRAGON_BASE = "net/magister/bookofdragons/entity/base/dragon/DragonBase";
    private static final String RIDE_CONTROL = "dev/beyondthebond/RideControl";

    /**
     * Beyond the Bond's handler, RiderMixin.btb$keepFlying in 0.1.4, instruction by instruction:
     * {@code return body.isQteActive() && !(body instanceof DragonBase d && ((RideControl) d).btb$flightQte());}
     * TravelTimedMixin adds this same check back. If a later version changes the handler, this
     * mod leaves it alone rather than guess what the new one should do.
     */
    private static final List<String> KNOWN_BTB_HANDLER = List.of(
            op(ALOAD, 1),
            op(INVOKEVIRTUAL, FAUNA_BASE + ".isQteActive()Z"),
            op(IFEQ, "-> 15"),
            op(ALOAD, 1),
            op(INSTANCEOF, DRAGON_BASE),
            op(IFEQ, "-> 13"),
            op(ALOAD, 1),
            op(CHECKCAST, DRAGON_BASE),
            op(ASTORE, 2),
            op(ALOAD, 2),
            op(CHECKCAST, RIDE_CONTROL),
            op(INVOKEINTERFACE, RIDE_CONTROL + ".btb$flightQte()Z"),
            op(IFNE, "-> 15"),
            op(ICONST_1),
            op(GOTO, "-> 16"),
            op(ICONST_0),
            op(IRETURN));

    /** A {@code @Redirect} handler on the isQteActive() call, found in one of a mod's mixins. */
    private record Handler(String mixinClass, MethodNode method) {
        String describe() {
            return mixinClass + "." + method.name;
        }
    }

    private static Boolean active;
    private static Handler btbHandler;

    private ConflictCheck() {}

    /** Whether to take the redirect off Beyond the Bond's handler and apply TravelTimedMixin. */
    public static synchronized boolean active() {
        if (active == null) {
            try {
                active = decide();
            } catch (RuntimeException | IOException e) {
                LOGGER.error("Could not read Beyond the Bond's and Draggle-Tail Utils' mixins, so this mod does nothing", e);
                active = false;
            }
        }
        return active;
    }

    /** Whether this is the Beyond the Bond handler that {@link #active()} decided to replace. */
    public static boolean isBtbHandler(String mixinClassName, MethodNode method) {
        return active()
                && btbHandler.mixinClass().equals(mixinClassName)
                && btbHandler.method().name.equals(method.name)
                && btbHandler.method().desc.equals(method.desc);
    }

    private static boolean decide() throws IOException {
        ModFileInfo btb = LoadingModList.get().getModFileById(BEYOND_THE_BOND);
        ModFileInfo dtu = LoadingModList.get().getModFileById(DRAGGLE_TAIL_UTILS);
        if (btb == null || dtu == null) {
            LOGGER.info("Beyond the Bond and Draggle-Tail Utils are not both installed, so there is nothing to do");
            return false;
        }
        String versions = "Beyond the Bond " + btb.versionString() + " and Draggle-Tail Utils " + dtu.versionString();

        List<Handler> dtuHandlers = qteRedirects(dtu);
        List<Handler> btbHandlers = qteRedirects(btb);
        if (dtuHandlers.isEmpty() || btbHandlers.isEmpty()) {
            LOGGER.info("With {}, only one of them redirects isQteActive() in FaunaBase.travelTimed, so they do not "
                    + "conflict and this mod does nothing. It can be removed.", versions);
            return false;
        }
        if (btbHandlers.size() != 1 || !KNOWN_BTB_HANDLER.equals(describe(btbHandlers.get(0).method()))) {
            LOGGER.error("With {}, Beyond the Bond's redirect of isQteActive() in FaunaBase.travelTimed ({}) is not the "
                    + "one this version of the compat mod knows how to replace, so it leaves it alone and the two "
                    + "mods will most likely still crash together. Look for a newer version of this mod at "
                    + "https://github.com/ISenseHostility/dtu-btb-compat",
                    versions, btbHandlers.stream().map(Handler::describe).toList());
            return false;
        }

        btbHandler = btbHandlers.get(0);
        LOGGER.info("{} both redirect isQteActive() in FaunaBase.travelTimed, and only one redirect can own a call. "
                + "Replacing Beyond the Bond's redirect ({}) with a @ModifyExpressionValue that does the same check and "
                + "chains with Draggle-Tail Utils' redirect ({}).",
                versions, btbHandler.describe(), dtuHandlers.stream().map(Handler::describe).toList());
        return true;
    }

    /** Every {@code @Redirect} on the isQteActive() call in travelTimed, in all of a mod's mixin configs. */
    private static List<Handler> qteRedirects(ModFileInfo mod) throws IOException {
        List<Handler> found = new ArrayList<>();
        for (ModFileParser.MixinConfig config : mod.getFile().getMixinConfigs()) {
            JsonObject json;
            try (Reader reader = Files.newBufferedReader(mod.getFile().findResource(config.config()))) {
                json = JsonParser.parseReader(reader).getAsJsonObject();
            }
            String pkg = json.get("package").getAsString();
            for (String side : List.of("mixins", "client", "server")) {
                JsonArray mixins = json.getAsJsonArray(side);
                if (mixins == null) continue;
                for (JsonElement mixin : mixins) {
                    String className = pkg + "." + mixin.getAsString();
                    Path file = mod.getFile().findResource(className.replace('.', '/') + ".class");
                    if (!Files.exists(file)) continue;
                    ClassNode node = new ClassNode();
                    new ClassReader(Files.readAllBytes(file)).accept(node, ClassReader.SKIP_FRAMES);
                    for (MethodNode method : node.methods) {
                        if (redirectsQteCall(method)) found.add(new Handler(className, method));
                    }
                }
            }
        }
        return found;
    }

    private static boolean redirectsQteCall(MethodNode method) {
        if (method.visibleAnnotations == null) return false;
        for (AnnotationNode annotation : method.visibleAnnotations) {
            if (!REDIRECT.equals(annotation.desc)) continue;
            Map<String, Object> values = values(annotation);
            boolean inTravelTimed = values.get("method") instanceof List<?> methods
                    && methods.stream().anyMatch(m -> m instanceof String s && s.startsWith(TRAVEL_TIMED));
            boolean atQteCall = values.get("at") instanceof AnnotationNode at
                    && QTE_CALL.equals(values(at).get("target"));
            if (inTravelTimed && atQteCall) return true;
        }
        return false;
    }

    private static Map<String, Object> values(AnnotationNode annotation) {
        Map<String, Object> map = new HashMap<>();
        if (annotation.values != null) {
            for (int i = 0; i + 1 < annotation.values.size(); i += 2) {
                map.put((String) annotation.values.get(i), annotation.values.get(i + 1));
            }
        }
        return map;
    }

    /** A method's instructions without labels, line numbers or frames; jumps give the index they go to. */
    private static List<String> describe(MethodNode method) {
        List<AbstractInsnNode> code = new ArrayList<>();
        Map<LabelNode, Integer> jumpTargets = new HashMap<>();
        List<LabelNode> labels = new ArrayList<>();
        for (AbstractInsnNode insn : method.instructions) {
            if (insn instanceof LabelNode label) {
                labels.add(label);
            } else if (insn.getOpcode() >= 0) {
                for (LabelNode label : labels) jumpTargets.put(label, code.size());
                labels.clear();
                code.add(insn);
            }
        }
        List<String> out = new ArrayList<>();
        for (AbstractInsnNode insn : code) {
            out.add(switch (insn) {
                case VarInsnNode var -> op(var.getOpcode(), var.var);
                case MethodInsnNode call -> op(call.getOpcode(), call.owner + "." + call.name + call.desc);
                case TypeInsnNode type -> op(type.getOpcode(), type.desc);
                case JumpInsnNode jump -> op(jump.getOpcode(), "-> " + jumpTargets.get(jump.label));
                default -> insn.getType() == AbstractInsnNode.INSN ? op(insn.getOpcode()) : op(insn.getOpcode(), "?");
            });
        }
        return out;
    }

    private static String op(int opcode, Object... operands) {
        StringBuilder sb = new StringBuilder(Integer.toString(opcode));
        for (Object operand : operands) sb.append(' ').append(operand);
        return sb.toString();
    }
}

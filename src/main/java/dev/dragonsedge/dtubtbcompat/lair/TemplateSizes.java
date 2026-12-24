package dev.dragonsedge.dtubtbcompat.lair;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * Where a structure goes depends only on its template's size and jigsaw blocks. Draggle-Tail Utils'
 * dragon lairs have no jigsaw blocks, but the game still loads a whole lair to learn that: two
 * million blocks, on the server thread when a Dragon Eye looks for one. This reads the size and the
 * list of block types from the file instead and skips over the blocks.
 */
public interface TemplateSizes {
    String NAMESPACE = "draggletailutils";
    /** Smaller templates load fast enough as they are. */
    int LARGE = 64 * 64 * 64;

    /** A template with the right size and no blocks, or null if this one has to be loaded to place it. */
    @Nullable StructureTemplate dtuBtbCompat$sizeOnly(ResourceLocation id);

    /** Reads the large templates' sizes ahead of time, so no search has to wait for it. */
    void dtuBtbCompat$readAhead();

    /** What {@link #dtuBtbCompat$sizeOnly} needs to know about a file; size is null when it is not a large template without jigsaw blocks. */
    static @Nullable Vec3i sizeIfLargeAndPlain(InputStream compressed) throws IOException {
        try (DataInputStream in = new DataInputStream(new FastBufferedInputStream(new java.util.zip.GZIPInputStream(compressed, 1 << 16)))) {
            NbtAccounter unlimited = NbtAccounter.unlimitedHeap();
            if (in.readByte() != Tag.TAG_COMPOUND) return null;
            in.readUTF();
            Vec3i size = null;
            for (byte type = in.readByte(); type != Tag.TAG_END; type = in.readByte()) {
                String name = in.readUTF();
                switch (name) {
                    case "size" -> {
                        ListTag list = (ListTag) TagTypes.getType(type).load(in, unlimited);
                        size = new Vec3i(list.getInt(0), list.getInt(1), list.getInt(2));
                        if ((long) size.getX() * size.getY() * size.getZ() < LARGE) return null;
                    }
                    case "palette", "palettes" -> {
                        if (hasJigsaw(TagTypes.getType(type).load(in, unlimited))) return null;
                    }
                    default -> TagTypes.getType(type).skip(in, unlimited);
                }
            }
            return size;
        }
    }

    private static boolean hasJigsaw(Tag palette) {
        if (palette instanceof CompoundTag state) return state.getString("Name").equals("minecraft:jigsaw");
        return palette instanceof ListTag list && list.stream().anyMatch(TemplateSizes::hasJigsaw);
    }
}

import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

/**
 * Writes the empty structure used by the GameTests (a box of air: the test framework clears the area, then each test
 * builds its own pyramid). Run from the repository root:
 *   java tools/MakeArena.java src/gametest/resources/data/radiantbeacons/structure/beacon_arena.nbt 15 12 15
 */
public class MakeArena {
    public static void main(String[] args) throws IOException {
        int sx = Integer.parseInt(args[1]), sy = Integer.parseInt(args[2]), sz = Integer.parseInt(args[3]);
        try (var out = new DataOutputStream(new GZIPOutputStream(new FileOutputStream(args[0])))) {
            out.writeByte(10); // root compound
            out.writeUTF("");
            out.writeByte(3); out.writeUTF("DataVersion"); out.writeInt(3955); // older data is upgraded by the game
            out.writeByte(9); out.writeUTF("size"); out.writeByte(3); out.writeInt(3);
            out.writeInt(sx); out.writeInt(sy); out.writeInt(sz);
            out.writeByte(9); out.writeUTF("palette"); out.writeByte(10); out.writeInt(1);
            out.writeByte(8); out.writeUTF("Name"); out.writeUTF("minecraft:air"); out.writeByte(0);
            out.writeByte(9); out.writeUTF("blocks"); out.writeByte(10); out.writeInt(0);
            out.writeByte(9); out.writeUTF("entities"); out.writeByte(10); out.writeInt(0);
            out.writeByte(0); // end of root
        }
    }
}

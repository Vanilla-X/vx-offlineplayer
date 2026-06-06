package net.vanillax.vxofflineplayer;

import de.tr7zw.nbtapi.NBT;
import de.tr7zw.nbtapi.iface.*;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

public class OfflinePlayerAPI {

    public  <R> R read(UUID uuid, Function<ReadableNBT, R> reader) throws IOException {
        ReadableNBT readWriteNBT = NBT.readFile(getPlayerDataFile(uuid));
        return reader.apply(readWriteNBT);
    }

    public void write(UUID uuid, Consumer<ReadWriteNBT> writer) throws IOException {
        NBTFileHandle fileHandle = NBT.getFileHandle(getPlayerDataFile(uuid));
        writer.accept(fileHandle);
        fileHandle.save();
    }

    public GameMode getGameMode(ReadableNBT nbt) {
        Integer integer = nbt.getInteger("playerGameType");
        return switch (integer) {
            case 0 -> GameMode.SURVIVAL;
            case 1 -> GameMode.CREATIVE;
            case 2 -> GameMode.ADVENTURE;
            case 3 -> GameMode.SPECTATOR;
            default -> throw new IllegalStateException("Invalid game mode: " + integer);
        };
    }

    public void setGameMode(ReadWriteNBT nbt, GameMode gameMode) {
        int value = switch (gameMode) {
            case SURVIVAL -> 0;
            case CREATIVE -> 1;
            case ADVENTURE -> 2;
            case SPECTATOR -> 3;
        };
        nbt.setInteger("playerGameType", value);
    }

    public Location getLocation(ReadableNBT nbt) {
        String dimension = nbt.getString("Dimension");
        ReadableNBTList<Double> positionValues = nbt.getDoubleList("Pos");
        double x = positionValues.get(0);
        double y = positionValues.get(1);
        double z = positionValues.get(2);

        ReadableNBTList<Float> rotationValues = nbt.getFloatList("Rotation");
        float yaw = rotationValues.get(0);
        float pitch = rotationValues.get(1);

        World world = Bukkit.getWorld(Key.key(dimension));
        return new Location(world, x, y, z, yaw, pitch);
    }

    public void setLocation(ReadWriteNBT nbt, Location location) {
        ReadWriteNBTList<Double> positionValues = nbt.getDoubleList("Pos");
        positionValues.set(0, location.getX());
        positionValues.set(1, location.getY());
        positionValues.set(2, location.getZ());

        ReadWriteNBTList<Float> rotationValues = nbt.getFloatList("Rotation");
        rotationValues.set(0, location.getYaw());
        rotationValues.set(1, location.getPitch());

        nbt.setString("Dimension", location.getWorld().getKey().toString());
    }

    public float getHealth(ReadableNBT nbt) {
        return nbt.getFloat("Health");
    }

    public void setHealth(ReadWriteNBT nbt, float health) {
        nbt.setFloat("Health", health);
    }

    private File getPlayerDataFile(UUID uuid) {
        return new File(getPlayerDataFileName(uuid));
    }

    private String getPlayerDataFileName(UUID uuid) {
        return "world/playerdata/" + uuid.toString() + ".dat";
    }

}

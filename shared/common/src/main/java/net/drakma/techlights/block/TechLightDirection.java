package net.drakma.techlights.block;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

/**
 * Six-way facing property matching the blockstate JSON ("up", "down", "north", "east", "south", "west").
 */
public enum TechLightDirection implements StringRepresentable {
    UP("up", Direction.UP),
    DOWN("down", Direction.DOWN),
    NORTH("north", Direction.NORTH),
    EAST("east", Direction.EAST),
    SOUTH("south", Direction.SOUTH),
    WEST("west", Direction.WEST);

    private final String serializedName;
    private final Direction mcDirection;

    TechLightDirection(String serializedName, Direction mcDirection) {
        this.serializedName = serializedName;
        this.mcDirection = mcDirection;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    @Override
    public String toString() {
        return serializedName;
    }

    public Direction toMcDirection() {
        return mcDirection;
    }

    public static TechLightDirection fromMcDirection(Direction direction) {
        for (TechLightDirection value : values()) {
            if (value.mcDirection == direction) {
                return value;
            }
        }
        return UP;
    }
}

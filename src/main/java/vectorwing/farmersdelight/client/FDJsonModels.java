package vectorwing.farmersdelight.client;

import vectorwing.farmersdelight.block.FeastBlock;
import vectorwing.farmersdelight.block.StoveBlock;
import vectorwing.farmersdelight.block.entity.TileEntityCabinet;
import vectorwing.farmersdelight.client.renderer.SkilletItemRenderer;
import vectorwing.farmersdelight.item.SkilletItemBlock;
import vectorwing.farmersdelight.registry.FDContent;
import vectorwing.farmersdelight.registry.FDItems;
import vectorwing.farmersdelight.registry.FDBlocks;
import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.listener.IJsonModelListener;
import moddedmite.rustedironcore.api.model.JsonModelRegistry;
import net.minecraft.Block;
import net.minecraft.BlockFence;
import net.minecraft.BlockFenceGate;
import net.minecraft.BlockWall;
import net.minecraft.EnumDirection;
import net.minecraft.IBlockAccess;

public final class FDJsonModels {

    public static void init() {
        Handlers.JsonModel.register(new IJsonModelListener() {
            @Override
            public void onJsonModelRegister(JsonModelRegistry registry) {
                FDBlocks.all().forEach((name, block) -> {
                    if (isStaticWildCrop(name)) {
                        registry.registerBlockModel(block, "farmersdelight:block/" + name);
                    } else {
                        registry.registerBlockState(block, "farmersdelight:" + name);
                    }
                    registry.registerBlockStateProperties(block, (registered, access, x, y, z, metadata, properties) -> {
                        properties.put("age", Integer.toString(age(name, metadata)));
                        properties.put("bites", Integer.toString(metadata & 3));
                        properties.put("composting", Integer.toString(metadata & 7));
                        properties.put("moisture", Integer.toString(metadata & 7));
                        properties.put("axis", axis(name, metadata));
                        properties.put("half", (metadata & 8) == 0 ? "lower" : "upper");
                        properties.put("part", name.equals("full_tatami_mat")
                                ? ((metadata & 8) == 0 ? "foot" : "head")
                                : ((metadata & 8) == 0 ? "lower" : "upper"));
                        properties.put("paired", Boolean.toString(name.equals("tatami") && (metadata & 8) != 0));
                        properties.put("in_wall", Boolean.toString(name.equals("rope_fence_gate")
                                && isGateInWall(block, access, x, y, z, metadata)));
                        properties.put("tied_to_bell", "false");
                        properties.put("ropelogged", Boolean.toString(name.equals("tomatoes_on_rope")));
                        properties.put("open", Boolean.toString(name.equals("rope_fence_gate") && (metadata & 4) != 0));
                        if (name.endsWith("_cabinet")) properties.put("open", Boolean.toString(access != null
                                && access.getBlockTileEntity(x, y, z) instanceof TileEntityCabinet cabinet
                                && cabinet.isOpen()));
                        properties.put("lit", Boolean.toString(name.equals("stove")
                                && StoveBlock.isLit(metadata)));
                        EnumDirection facing = block.getDirectionFacing(metadata);
                        if (facing != null) properties.put("facing", facing.getDescriptor(false));
                        properties.put("support", support(name, access, x, y, z));
                        properties.put("supporting", Boolean.toString(access != null
                                && access.getBlock(x, y + 1, z) == FDBlocks.get("rice_panicles")));
                        if (block instanceof FeastBlock feast) {
                            properties.put("servings", Integer.toString(feast.servingsLeft(metadata)));
                        }
                        if (name.equals("rope_fence") && access != null) {
                            properties.put("north", Boolean.toString(connectsRopeFence(access, x, y, z - 1, EnumDirection.NORTH)));
                            properties.put("east", Boolean.toString(connectsRopeFence(access, x + 1, y, z, EnumDirection.EAST)));
                            properties.put("south", Boolean.toString(connectsRopeFence(access, x, y, z + 1, EnumDirection.SOUTH)));
                            properties.put("west", Boolean.toString(connectsRopeFence(access, x - 1, y, z, EnumDirection.WEST)));
                        } else if (isConnecting(name) && access != null) {
                            properties.put("north", Boolean.toString(connects(access.getBlock(x, y, z - 1))));
                            properties.put("east", Boolean.toString(connects(access.getBlock(x + 1, y, z))));
                            properties.put("south", Boolean.toString(connects(access.getBlock(x, y, z + 1))));
                            properties.put("west", Boolean.toString(connects(access.getBlock(x - 1, y, z))));
                        }
                    });
                    if (FDContent.GENERATED_BLOCK_ITEMS.contains(name)
                            && FDBlocks.getItem(name) != null) {
                        registry.registerItemModel(FDBlocks.getItem(name), "farmersdelight:item/" + name);
                    }
                });
                FDItems.all().forEach((name, item) ->
                        registry.registerItemModel(item, "farmersdelight:item/" + name));
                registry.registerItemModel(FDBlocks.RICE_BALE, "farmersdelight:item/rice_bale");
                registry.registerItemModelPredicate(FDBlocks.SKILLET, "cooking",
                        (stack, entity) -> SkilletItemBlock.hasCookingIngredient(stack) ? 1.0F : 0.0F);
                registry.registerBuiltInRenderer(FDBlocks.SKILLET, new SkilletItemRenderer());
            }
        });
    }

    private static int age(String name, int metadata) {
        int growth = metadata & 7;
        if (name.equals("budding_tomatoes")) return Math.min(growth, 4);
        if (name.equals("tomatoes") || name.equals("tomatoes_on_rope")) return metadata & 3;
        if (name.equals("rice") || name.equals("rice_panicles")) return metadata & 3;
        return growth;
    }

    private static String axis(String name, int metadata) {
        if (!name.equals("straw_bale")) return "y";
        if ((metadata & 4) != 0) return "x";
        if ((metadata & 8) != 0) return "z";
        return "y";
    }

    private static String support(String name, IBlockAccess access, int x, int y, int z) {
        if (access == null) return name.equals("skillet") ? "false" : "none";
        if (name.equals("skillet")) {
            return Boolean.toString(access.getBlock(x, y - 1, z) == FDBlocks.get("stove"));
        }
        if (name.equals("cooking_pot")) {
            return access.getBlock(x, y - 1, z) == FDBlocks.get("stove") ? "tray" : "none";
        }
        return "none";
    }

    private static boolean isConnecting(String name) {
        return name.equals("rope") || name.equals("rope_fence") || name.equals("safety_net");
    }

    private static boolean isStaticWildCrop(String name) {
        return name.startsWith("wild_") && !name.equals("wild_rice");
    }

    private static boolean connects(Block block) {
        return block != null && (block == FDBlocks.get("rope") || block == FDBlocks.get("rope_fence")
                || block == FDBlocks.get("rope_fence_gate") || block == FDBlocks.get("safety_net")
                || Block.isNormalCube(block));
    }

    private static boolean connectsRopeFence(IBlockAccess access, int x, int y, int z, EnumDirection connectionDirection) {
        Block neighbor = access.getBlock(x, y, z);
        if (neighbor == FDBlocks.get("rope_fence")) {
            return true;
        }
        if (neighbor == FDBlocks.get("rope_fence_gate")) {
            EnumDirection gateFacing = neighbor.getDirectionFacing(access.getBlockMetadata(x, y, z));
            return gateFacing != null && isNorthSouth(gateFacing) != isNorthSouth(connectionDirection);
        }
        return neighbor != null
                && !(neighbor instanceof BlockFence)
                && !(neighbor instanceof BlockFenceGate)
                && neighbor.connectsWithFence();
    }

    private static boolean isGateInWall(Block gate, IBlockAccess access, int x, int y, int z, int metadata) {
        if (access == null) {
            return false;
        }
        EnumDirection facing = gate.getDirectionFacing(metadata);
        if (facing == null) {
            return false;
        }
        if (isNorthSouth(facing)) {
            return access.getBlock(x - 1, y, z) instanceof BlockWall
                    && access.getBlock(x + 1, y, z) instanceof BlockWall;
        }
        return access.getBlock(x, y, z - 1) instanceof BlockWall
                && access.getBlock(x, y, z + 1) instanceof BlockWall;
    }

    private static boolean isNorthSouth(EnumDirection direction) {
        return direction == EnumDirection.NORTH || direction == EnumDirection.SOUTH;
    }

}

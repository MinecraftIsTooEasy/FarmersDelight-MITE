package vectorwing.farmersdelight.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import vectorwing.farmersdelight.block.StoveBlock;
import vectorwing.farmersdelight.compat.OffhandCompat;
import vectorwing.farmersdelight.network.FDNetworking;
import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.block.entity.TileEntitySkillet;
import vectorwing.farmersdelight.recipe.FDJsonRecipeLoader;
import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.AttributeModifier;
import net.minecraft.Block;
import net.minecraft.DamageSource;
import net.minecraft.Enchantment;
import net.minecraft.EnchantmentHelper;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumQuality;
import net.minecraft.EnumItemInUseAction;
import net.minecraft.FurnaceRecipes;
import net.minecraft.IDamageableItem;
import net.minecraft.Item;
import net.minecraft.ItemBlock;
import net.minecraft.ItemFood;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.NBTTagCompound;
import net.minecraft.SharedMonsterAttributes;
import net.minecraft.World;

public final class SkilletItemBlock extends ItemBlock implements IDamageableItem {

    private static final float ATTACK_DAMAGE = 7.0F;
    private static final int DEFAULT_COOKING_TIME = 600;

    public SkilletItemBlock(Block block) {
        super(block);
        setMaxStackSize(1);
        setMaxDamage(Item.swordIron.getMaxDamage(EnumQuality.average) * 2);
        setFull3D();
    }

    public static boolean hasCookingIngredient(ItemStack stack) {
        return stack != null
                && stack.getItem() instanceof SkilletItemBlock
                && stack.hasTagCompound()
                && stack.getTagCompound().hasKey("Cooking");
    }

    @Override
    public Multimap getItemAttributeModifiers() {
        Multimap modifiers = HashMultimap.create();
        modifiers.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
                new AttributeModifier(field_111210_e, "Skillet modifier", ATTACK_DAMAGE, 0));
        return modifiers;
    }

    @Override
    public float getMeleeDamageBonus() {
        return ATTACK_DAMAGE;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (!target.worldObj.isRemote) {
            stack.tryDamageItem(DamageSource.generic, 50, attacker);
            target.worldObj.playSoundAtEntity(target, FDSounds.SKILLET_ATTACK_STRONG.toString(),
                    1.0F, target.getRNG().nextFloat() * 0.2F + 0.9F);
        }
        return true;
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlIsDown) {
        if (player.isSneaking()) return super.onItemRightClick(player, partialTick, ctrlIsDown);
        ItemStack skillet = player.getHeldItemStack();
        if (skillet == null || !isNearHeatSource(player)) return false;
        NBTTagCompound tag = skillet.hasTagCompound() ? skillet.getTagCompound() : null;
        if (tag == null || !tag.hasKey("Cooking")) {
            ItemStack input = OffhandCompat.getOtherHandItem(player);
            if (cannotCookInput(input)) {
                if (player.onServer()) {
                    FDNetworking.HOTBAR_HINT.showTranslated(player, "item.farmersdelight.skillet.how_to_cook");
                }
                return true;
            }
            if (player.onServer()) {
                ItemStack cooking = input.copy();
                cooking.stackSize = 1;
                if (!OffhandCompat.consumeOneFromOtherHand(player, input)) return true;
                if (tag == null) {
                    tag = new NBTTagCompound();
                    skillet.setTagCompound(tag);
                }
                NBTTagCompound cookingTag = new NBTTagCompound();
                cooking.writeToNBT(cookingTag);
                tag.setCompoundTag("Cooking", cookingTag);
                tag.setInteger("CookTimeHandheld",
                        FDJsonRecipeLoader.getCookingTime(cooking, DEFAULT_COOKING_TIME));
                player.inventory.onInventoryChanged();
            }
        }
        player.setHeldItemInUse();
        return true;
    }

    @Override
    public EnumItemInUseAction getItemInUseAction(ItemStack stack, EntityPlayer player) {
        // MITE requires a non-null action only while setHeldItemInUse() starts the
        // timer. Once active, expose no pose so it does not append BLOCK matrices;
        // the original skillet also uses neither the shield nor bow transform.
        return player.getItemInUse() == stack ? null : EnumItemInUseAction.BLOCK;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        int cookingTime = DEFAULT_COOKING_TIME;
        if (stack != null && stack.hasTagCompound()) {
            NBTTagCompound tag = stack.getTagCompound();
            if (tag.hasKey("CookTimeHandheld")) cookingTime = tag.getInteger("CookTimeHandheld");
            if (tag.hasKey("Cooking")) {
                ItemStack input = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Cooking"));
                if (input != null && !tag.hasKey("CookTimeHandheld")) {
                    cookingTime = FDJsonRecipeLoader.getCookingTime(input, DEFAULT_COOKING_TIME);
                }
            }
        }
        int fireAspect = stack == null ? 0
                : EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect, stack);
        return TileEntitySkillet.getSkilletCookingTime(cookingTime, fireAspect);
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
        if (!world.isRemote && remaining > 0) returnCookingIngredient(stack, player);
    }

    @Override
    public void onItemUseFinish(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || !stack.hasTagCompound()) return;
        NBTTagCompound tag = stack.getTagCompound();
        if (!tag.hasKey("Cooking")) return;
        ItemStack input = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Cooking"));
        ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(input, -1);
        tag.removeTag("Cooking");
        tag.removeTag("CookTimeHandheld");
        if (result == null || !(result.getItem() instanceof ItemFood)) {
            giveOrDrop(player, input);
        } else {
            giveOrDrop(player, result.copy());
        }
        player.inventory.onInventoryChanged();
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (!world.isRemote && held && entity instanceof EntityPlayer player
                && player.getItemInUse() == stack && stack.hasTagCompound()) {
            NBTTagCompound tag = stack.getTagCompound();
            if (tag.hasKey("FlipTimeStamp")
                    && world.getTotalWorldTime() - tag.getLong("FlipTimeStamp") > 12L) {
                tag.removeTag("FlipTimeStamp");
                tag.setBoolean("Flipped", !tag.getBoolean("Flipped"));
                world.playSoundAtEntity(player, FDSounds.SKILLET_ADD_FOOD.toString(), 0.4F,
                        world.rand.nextFloat() * 0.2F + 0.9F);
                player.inventory.onInventoryChanged();
            }
        }
        if (world.isRemote && held && entity instanceof EntityPlayer player
                && player.getItemInUse() == stack && world.rand.nextInt(50) == 0) {
            world.playSoundAtEntity(player, FDSounds.SKILLET_SIZZLE.toString(), 0.4F,
                    world.rand.nextFloat() * 0.2F + 0.9F);
        }
    }

    private static boolean cannotCookInput(ItemStack input) {
        if (input == null || input.stackSize <= 0) return true;
        ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(input, -1);
        return result == null || !(result.getItem() instanceof ItemFood);
    }

    private static void returnCookingIngredient(ItemStack skillet, EntityPlayer player) {
        if (!skillet.hasTagCompound()) return;
        NBTTagCompound tag = skillet.getTagCompound();
        if (!tag.hasKey("Cooking")) return;
        ItemStack input = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Cooking"));
        tag.removeTag("Cooking");
        tag.removeTag("CookTimeHandheld");
        giveOrDrop(player, input);
        player.inventory.onInventoryChanged();
    }

    private static void giveOrDrop(EntityPlayer player, ItemStack stack) {
        if (stack != null && !player.inventory.addItemStackToInventory(stack)) player.dropPlayerItem(stack);
    }

    private static boolean isNearHeatSource(EntityPlayer player) {
        if (player.isBurning()) return true;
        int centerX = player.getBlockPosX();
        int centerY = player.getBlockPosY();
        int centerZ = player.getBlockPosZ();
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
            Block block = player.worldObj.getBlock(centerX + dx, centerY + dy, centerZ + dz);
            if (block == Block.fire || block == Block.lavaMoving || block == Block.lavaStill
                    || block == Block.furnaceBurning
                    || block == FDBlocks.get("stove")
                    && StoveBlock.isLit(
                    player.worldObj.getBlockMetadata(centerX + dx, centerY + dy, centerZ + dz))) return true;
        }
        return false;
    }

    @Override
    public int getNumComponentsForDurability() {
        return 4;
    }

    @Override
    public int getRepairCost() {
        return 8;
    }

    @Override
    public Material getMaterialForDurability() {
        return Material.iron;
    }
}

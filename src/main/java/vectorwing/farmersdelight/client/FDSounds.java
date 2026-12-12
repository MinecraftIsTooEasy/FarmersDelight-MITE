package vectorwing.farmersdelight.client;

import net.minecraft.ResourceLocation;
import net.xiaoyu233.fml.reload.event.SoundsRegisterEvent;

public final class FDSounds {

    public static final ResourceLocation WOOD_STEP = sound("block.wood.step");
    public static final ResourceLocation LANTERN_BREAK = sound("block.lantern.break");
    public static final ResourceLocation LANTERN_STEP = sound("block.lantern.step");
    public static final ResourceLocation LANTERN_PLACE = sound("block.lantern.place");
    public static final ResourceLocation CROP_BREAK = sound("block.crop.break");
    public static final ResourceLocation CROP_PLACE = sound("block.crop.place");
    public static final ResourceLocation HANGING_SIGN_BREAK = sound("block.hanging_sign.break");
    public static final ResourceLocation HANGING_SIGN_STEP = sound("block.hanging_sign.step");
    public static final ResourceLocation HANGING_SIGN_PLACE = sound("block.hanging_sign.place");
    public static final ResourceLocation CABINET_OPEN = sound("block.cabinet.open");
    public static final ResourceLocation CABINET_CLOSE = sound("block.cabinet.close");
    public static final ResourceLocation COOKING_POT_BOIL = sound("block.cooking_pot.boil_water");
    public static final ResourceLocation COOKING_POT_BOIL_SOUP = sound("block.cooking_pot.boil_soup");
    public static final ResourceLocation CUTTING_BOARD_PLACE = sound("block.cutting_board.place_item");
    public static final ResourceLocation CUTTING_BOARD_REMOVE = sound("block.cutting_board.remove_item");
    public static final ResourceLocation CUTTING_BOARD_CARVE = sound("block.cutting_board.carve_tool");
    public static final ResourceLocation CUTTING_BOARD_KNIFE = sound("block.cutting_board.knife");
    public static final ResourceLocation FOOD_SLICE = sound("block.food.slice");
    public static final ResourceLocation FOOD_TAKE_PORTION = sound("block.food.take_portion");
    public static final ResourceLocation STOVE_CRACKLE = sound("block.stove.crackle");
    public static final ResourceLocation TOMATO_PICK = sound("block.tomatoes.pick_tomatoes");
    public static final ResourceLocation ROPE_FENCE_GATE_OPEN = sound("block.rope_fence_gate.open");
    public static final ResourceLocation ROPE_FENCE_GATE_CLOSE = sound("block.rope_fence_gate.close");
    public static final ResourceLocation SKILLET_ADD_FOOD = sound("block.skillet.add_food");
    public static final ResourceLocation SKILLET_SIZZLE = sound("block.skillet.sizzle");
    public static final ResourceLocation SKILLET_ATTACK_STRONG = sound("block.skillet.attack_strong");
    public static final ResourceLocation SKILLET_ATTACK_WEAK = sound("block.skillet.attack_weak");
    public static final ResourceLocation ROTTEN_TOMATO_HIT = sound("entity.rotten_tomato.hit");
    public static final ResourceLocation ROTTEN_TOMATO_THROW = sound("entity.rotten_tomato.throw");
    public static final ResourceLocation AXE_STRIP = sound("item.axe.strip");
    public static final ResourceLocation FIRECHARGE_USE = sound("item.firecharge.use");
    public static final ResourceLocation GENERIC_EXTINGUISH_FIRE = sound("entity.generic.extinguish_fire");
    public static final ResourceLocation HORSE_EAT = sound("entity.horse.eat");
    public static final ResourceLocation PLAYER_ATTACK_CRIT = sound("entity.player.attack.crit");

    public static void register(SoundsRegisterEvent event) {
        event.registerSound(WOOD_STEP, 6);
        event.registerSound(LANTERN_BREAK, 6);
        event.registerSound(LANTERN_STEP, 6);
        event.registerSound(LANTERN_PLACE, 6);
        event.registerSound(CROP_BREAK, 6);
        event.registerSound(CROP_PLACE, 6);
        event.registerSound(HANGING_SIGN_BREAK, 4);
        event.registerSound(HANGING_SIGN_STEP, 4);
        event.registerSound(HANGING_SIGN_PLACE, 4);
        event.registerSound(CABINET_OPEN, 2);
        event.registerSound(CABINET_CLOSE);
        event.registerSound(COOKING_POT_BOIL, 2);
        event.registerSound(COOKING_POT_BOIL_SOUP, 3);
        event.registerSound(CUTTING_BOARD_PLACE, 4);
        event.registerSound(CUTTING_BOARD_REMOVE, 6);
        event.registerSound(CUTTING_BOARD_CARVE, 4);
        event.registerSound(CUTTING_BOARD_KNIFE, 2);
        event.registerSound(FOOD_SLICE, 4);
        event.registerSound(FOOD_TAKE_PORTION, 6);
        event.registerSound(STOVE_CRACKLE, 6);
        event.registerSound(TOMATO_PICK, 2);
        event.registerSound(ROPE_FENCE_GATE_OPEN, 3);
        event.registerSound(ROPE_FENCE_GATE_CLOSE, 3);
        event.registerSound(SKILLET_ADD_FOOD, 2);
        event.registerSound(SKILLET_SIZZLE, 3);
        event.registerSound(SKILLET_ATTACK_STRONG);
        event.registerSound(SKILLET_ATTACK_WEAK);
        event.registerSound(ROTTEN_TOMATO_HIT, 2);
        event.registerSound(ROTTEN_TOMATO_THROW);
        event.registerSound(AXE_STRIP, 4);
        event.registerSound(FIRECHARGE_USE);
        event.registerSound(GENERIC_EXTINGUISH_FIRE);
        event.registerSound(HORSE_EAT, 5);
        event.registerSound(PLAYER_ATTACK_CRIT, 3);
    }

    private static ResourceLocation sound(String path) {
        return new ResourceLocation("farmersdelight", path);
    }

}

package com.oeasyo.sheepgoat;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * 🐐 SheepGoat — 绵羊山羊杂交
 */
public class SheepGoat extends Sheep {

    public SheepGoat(EntityType<? extends SheepGoat> entityType, Level level) {
        super((EntityType<? extends Sheep>) entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Sheep.createAttributes();
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                         MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        this.setColor(Sheep.getRandomSheepColor(level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnType, groupData);
    }

    // 🎵 山羊叫声
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.GOAT_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.GOAT_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GOAT_DEATH; }
    @Override protected void playStepSound(BlockPos p, BlockState s) {
        this.playSound(SoundEvents.GOAT_STEP, 0.15f, 1.0f);
    }

    /** 繁殖 — 子代颜色用合成表逻辑（羊 + 羊 = 混合色）*/
    @Override
    public SheepGoat getBreedOffspring(ServerLevel level, net.minecraft.world.entity.AgeableMob other) {
        SheepGoat baby = SheepGoatMod.SHEEP_GOAT.get().create(level);
        if (baby != null && other instanceof Sheep otherSheep) {
            DyeColor c1 = this.getColor();
            DyeColor c2 = otherSheep.getColor();
            // 用合成表逻辑混色（MC 原版机制：两个染料合成 = 混合色）
            CraftingInput input = CraftingInput.of(2, 1, List.of(
                new ItemStack(DyeItem.byColor(c1)),
                new ItemStack(DyeItem.byColor(c2))
            ));
            baby.setColor(level.getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(r -> ((CraftingRecipe) r.value()).assemble(input, level.registryAccess())
                    .getItem())
                .filter(DyeItem.class::isInstance)
                .map(i -> ((DyeItem) i).getDyeColor())
                .orElseGet(() -> level.random.nextBoolean() ? c1 : c2));
        }
        return baby;
    }
}

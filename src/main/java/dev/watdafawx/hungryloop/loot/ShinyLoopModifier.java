package dev.watdafawx.hungryloop.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.watdafawx.hungryloop.Config;
import dev.watdafawx.hungryloop.HungryLoop;
import dev.watdafawx.hungryloop.ModItems;
import dev.watdafawx.hungryloop.component.LoopContents;
import dev.watdafawx.hungryloop.component.ModDataComponents;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.function.Supplier;

/**
 * Adds a shiny Hungry Loop to any chest loot table, modded ones included (see
 * {@code data/hungryloop/loot_modifiers/shiny_hungry_loop.json}). Shiny loops are loot-only and start
 * with several slots already unlocked.
 *
 * <p>A "chest table" is one under a {@code chests/} folder in any namespace: packs swap vanilla
 * structures for modded ones, so a fixed table list misses most of what players open. The roll
 * chance is a codec field.
 */
public class ShinyLoopModifier extends LootModifier {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> REGISTER =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, HungryLoop.MODID);

    public static final Supplier<MapCodec<ShinyLoopModifier>> CODEC = REGISTER.register("shiny_loop",
            () -> RecordCodecBuilder.mapCodec(inst -> LootModifier.codecStart(inst)
                    .and(Codec.floatRange(0f, 1f).fieldOf("chance").forGetter(m -> m.chance))
                    .apply(inst, ShinyLoopModifier::new)));

    private final float chance;

    /** For datagen. */
    public static ShinyLoopModifier of(float chance) {
        return new ShinyLoopModifier(new LootItemCondition[0], chance);
    }

    protected ShinyLoopModifier(LootItemCondition[] conditions, float chance) {
        super(conditions);
        this.chance = chance;
    }

    private static boolean isChestTable(ResourceLocation table) {
        String path = table.getPath();
        return path.startsWith("chests/") || path.contains("/chests/");
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!isChestTable(context.getQueriedLootTableId())) return generatedLoot;
        if (context.getRandom().nextFloat() >= chance) return generatedLoot;

        int base = Config.startSlots(true);

        ItemStack loop = new ItemStack(ModItems.HUNGRY_LOOP.get());
        loop.set(ModDataComponents.LOOP_CONTENTS.get(),
                new LoopContents(base, 0, 0, true, 0, List.of(), LoopContents.ALL_RENDER, true));

        generatedLoot.add(loop);
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}

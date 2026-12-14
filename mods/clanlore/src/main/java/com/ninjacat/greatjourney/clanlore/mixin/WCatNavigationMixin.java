package com.ninjacat.greatjourney.clanlore.mixin;

import com.ninjacat.greatjourney.clanlore.nav.CatNavigation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.snowteb.warriorcats_events.entity.custom.wcat.WCatEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Gives every Warrior Cats Events cat the Clan cats' own way-finding ({@link CatNavigation}). */
@Mixin(value = WCatEntity.class, remap = false)
public abstract class WCatNavigationMixin extends TamableAnimal {
    private WCatNavigationMixin(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new CatNavigation(this, level);
    }
}

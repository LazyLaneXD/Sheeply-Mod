package io.github.lazylanexd.sheeply.mixin;

import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemEntity.class)
public interface ItemMergeInvoker {
    @Invoker("tryMerge")
    void sheeply$tryMerge();
}

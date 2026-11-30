package dev.netheritecount.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
    @Accessor("leftPos")
    int netheritecount$left();

    @Accessor("topPos")
    int netheritecount$top();

    @Accessor("imageWidth")
    int netheritecount$width();

    @Accessor("imageHeight")
    int netheritecount$height();
}

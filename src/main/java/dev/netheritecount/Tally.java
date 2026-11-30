package dev.netheritecount;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.List;

public final class Tally {
    public long blocks, ingots, scrap, debris;

    public void add(ItemStack stack) {
        if (stack.isEmpty()) return;
        addPlain(stack);
        ItemContainerContents inside = stack.get(DataComponents.CONTAINER);
        if (inside != null) {
            for (ItemStack inner : inside.nonEmptyItems()) addPlain(inner);
        }
    }

    private void addPlain(ItemStack s) {
        int n = s.getCount();
        if (s.is(Items.NETHERITE_BLOCK)) blocks += n;
        else if (s.is(Items.NETHERITE_INGOT)) ingots += n;
        else if (s.is(Items.NETHERITE_SCRAP)) scrap += n;
        else if (s.is(Items.ANCIENT_DEBRIS)) debris += n;
    }

    public void addAll(Tally o) {
        blocks += o.blocks;
        ingots += o.ingots;
        scrap += o.scrap;
        debris += o.debris;
    }

    public long units() {
        return blocks * 36 + ingots * 4 + scrap + debris;
    }

    public boolean isEmpty() {
        return units() == 0;
    }

    public String total(Config.Unit unit) {
        long u = units();
        if (unit == Config.Unit.DEBRIS) return u + " debris";
        long whole = u / 4;
        String frac = switch ((int) (u % 4)) {
            case 1 -> ".25";
            case 2 -> ".5";
            case 3 -> ".75";
            default -> "";
        };
        boolean one = whole == 1 && frac.isEmpty();
        return whole + frac + (one ? " ingot" : " ingots");
    }

    public String breakdown() {
        List<String> parts = new ArrayList<>();
        if (blocks > 0) parts.add(blocks + (blocks == 1 ? " block" : " blocks"));
        if (ingots > 0) parts.add(ingots + (ingots == 1 ? " ingot" : " ingots"));
        if (scrap > 0) parts.add(scrap + " scrap");
        if (debris > 0) parts.add(debris + " debris");
        return String.join(", ", parts);
    }
}

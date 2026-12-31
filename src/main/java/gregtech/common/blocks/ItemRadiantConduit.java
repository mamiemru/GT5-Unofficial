package gregtech.common.blocks;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import gregtech.common.tileentities.machines.radiant.RadiantConduitPath;

public class ItemRadiantConduit extends ItemBlock {

    public ItemRadiantConduit(Block block) {
        super(block);
        setMaxDamage(0);
        setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName(stack) + "." + getDamage(stack);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
        final boolean colored = ((BlockRadiantConduit) field_150939_a).isColored();
        tooltip.add(
            StatCollector.translateToLocal(
                colored ? "tile.gt.radiant_conduit.tooltip.colored" : "tile.gt.radiant_conduit.tooltip.uncolored"));
        tooltip.add(
            StatCollector
                .translateToLocalFormatted("tile.gt.radiant_conduit.tooltip.length", RadiantConduitPath.MAX_LENGTH));
    }
}

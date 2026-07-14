package com.oierbravo.createsifter.content.contraptions.components.brasss_sifter;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "createsifter-brass-sifter")
public class BrassSifterConfig implements ConfigData {
    @Comment("Stress impact")
    public float stressImpact = 8.0f;
    
    @Comment("Minimum speed for brass sifter to operate (RPM)")
    public float minimumSpeed = 16.0f;
    
    @Comment("Output inventory capacity")
    public int outputCapacity = 64;
    
    @Comment("Items processed per cycle")
    public int itemsPerCycle = 8;

    public float getStressImpact() {
        return stressImpact;
    }

    public float getMinimumSpeed() {
        return minimumSpeed;
    }

    public int getOutputCapacity() {
        return outputCapacity;
    }

    public int getItemsPerCycle() {
        return itemsPerCycle;
    }
}
package com.oierbravo.createsifter.content.contraptions.components.sifter;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "createsifter-sifter")
public class SifterConfig implements ConfigData {
    @Comment("Stress impact")
    public float stressImpact = 4.0f;
    
    @Comment("Minimum speed for sifter to operate (RPM)")
    public float minimumSpeed = 1.0f;
    
    @Comment("Output inventory capacity")
    public int outputCapacity = 16;
    
    @Comment("Render sifted block in sifter")
    public boolean renderSiftedBlock = true;
    
    @Comment("Render moving mesh")
    public boolean renderMovingMesh = true;

    public float getStressImpact() {
        return stressImpact;
    }

    public float getMinimumSpeed() {
        return minimumSpeed;
    }

    public int getOutputCapacity() {
        return outputCapacity;
    }

    public boolean shouldRenderSiftedBlock() {
        return renderSiftedBlock;
    }

    public boolean shouldRenderMovingMesh() {
        return renderMovingMesh;
    }
}
package com.oierbravo.createsifter.register;

import com.oierbravo.createsifter.content.contraptions.components.brasss_sifter.BrassSifterConfig;
import com.oierbravo.createsifter.content.contraptions.components.sifter.SifterConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;

public class ModConfigs {
    public static void register() {
        AutoConfig.register(SifterConfig.class, Toml4jConfigSerializer::new);
        AutoConfig.register(BrassSifterConfig.class, Toml4jConfigSerializer::new);
    }

    public static SifterConfig getSifterConfig() {
        return AutoConfig.getConfigHolder(SifterConfig.class).getConfig();
    }

    public static BrassSifterConfig getBrassSifterConfig() {
        return AutoConfig.getConfigHolder(BrassSifterConfig.class).getConfig();
    }
}
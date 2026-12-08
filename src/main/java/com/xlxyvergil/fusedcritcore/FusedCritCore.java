package com.xlxyvergil.fusedcritcore;

import com.xlxyvergil.fusedcritcore.attribute.CoreAttributes;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// 统一暴击核心：只负责注册暴击属性并结算暴击，不读任何配置文件。
// 作为独立 mod 由玩家安装；宿主模组只在编译期按 CurseForge 坐标依赖它，不再内嵌。
@Mod(FusedCritCore.MODID)
public final class FusedCritCore {

    // 核心 modid：沿用 fusedcritical，属性命名空间与现有存档、语言文件键保持不变
    public static final String MODID = "fusedcritical";

    // Forge 1.20.1 的 FMLModContainer 只做 getDeclaredConstructor()（无参）反射实例化，
    // 注入式构造器要到 1.20.2+/NeoForge 才支持，因此这里必须有无参构造器。
    public FusedCritCore() {
        this(FMLJavaModLoadingContext.get());
    }

    public FusedCritCore(FMLJavaModLoadingContext context) {
        CoreAttributes.ATTRIBUTES.register(context.getModEventBus());
    }
}

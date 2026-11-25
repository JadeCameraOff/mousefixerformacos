package ru.bestlion.mousefix;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

import java.util.Map;

@IFMLLoadingPlugin.Name("MouseMacOSFixer")
@IFMLLoadingPlugin.MCVersion("1.8.9")
@IFMLLoadingPlugin.TransformerExclusions({"ru.bestlion.mousefix."})
public final class MouseFixCorePlugin implements IFMLLoadingPlugin {
    public String[] getASMTransformerClass() { return new String[] { "ru.bestlion.mousefix.MouseFixTransformer" }; }
    public String getModContainerClass() { return null; }
    public String getSetupClass() { return null; }
    public void injectData(Map<String, Object> data) { }
    public String getAccessTransformerClass() { return null; }
}

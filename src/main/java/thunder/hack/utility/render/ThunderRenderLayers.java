package thunder.hack.utility.render;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Identifier;
import thunder.hack.injection.accesors.IRenderLayerFactory;

import java.util.HashMap;
import java.util.Map;

public final class ThunderRenderLayers {
    private ThunderRenderLayers() {}
    private static final Map<Identifier, RenderLayer> GUI_TEXTURED = new HashMap<>();
    private static final RenderLayer GUI_COLOR = IRenderLayerFactory.thunderhack$of("th_gui_color",
            RenderSetup.builder(RenderPipelines.GUI).build());

    public static RenderLayer guiColor() {
        return GUI_COLOR;
    }

    public static RenderLayer guiTextured(Identifier texture) {
        return GUI_TEXTURED.computeIfAbsent(texture, id ->
                IRenderLayerFactory.thunderhack$of("th_gui_textured",
                        RenderSetup.builder(RenderPipelines.GUI_TEXTURED).texture("Sampler0", id).build()));
    }
}

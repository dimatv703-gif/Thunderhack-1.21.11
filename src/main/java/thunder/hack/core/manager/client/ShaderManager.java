package thunder.hack.core.manager.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.util.Identifier;
import thunder.hack.core.manager.IManager;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Post-effect manager migrated to the 1.21.11 FrameGraph-backed post pipeline.
 * Render tasks remain queued by the original Shaders module; the effect is
 * submitted through Minecraft's ShaderLoader instead of Satin's removed
 * framebuffer/JsonEffectShaderProgram implementation.
 */
public class ShaderManager implements IManager {
    private static final List<RenderTask> tasks = new ArrayList<>();
    private final Map<Shader, PostEffectProcessor> processors = new EnumMap<>(Shader.class);
    public float time;

    public void renderShader(Runnable runnable, Shader mode) {
        tasks.add(new RenderTask(runnable, mode));
    }

    public void renderShaders() {
        if (tasks.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getFramebuffer() == null) {
            tasks.clear();
            return;
        }

        for (RenderTask task : List.copyOf(tasks)) {
            // Keep the original render callback: it draws the selected entity/hand
            // geometry before the corresponding post pass is applied.
            task.task().run();
            PostEffectProcessor processor = getShader(task.shader());
            if (processor != null) {
                try {
                    processor.render(client.getFramebuffer(), ObjectAllocator.TRIVIAL);
                } catch (RuntimeException exception) {
                    // A broken resource-pack shader must not stop world rendering.
                    client.getLogger().error("ThunderHack post effect failed: " + task.shader(), exception);
                }
            }
        }
        tasks.clear();
        time += 0.008f;
    }

    public void applyShader(Runnable runnable, Shader mode) {
        renderShader(runnable, mode);
    }

    public PostEffectProcessor getShader(Shader mode) {
        PostEffectProcessor cached = processors.get(mode);
        if (cached != null) return cached;
        String id = switch (mode) {
            case Gradient -> "gradient";
            case Smoke -> "smoke";
            case Snow -> "snow";
            case Fade -> "fade";
            default -> "outline";
        };
        try {
            PostEffectProcessor loaded = MinecraftClient.getInstance().getShaderLoader()
                    .loadPostEffect(Identifier.of("thunderhack", id), Set.of());
            if (loaded != null) processors.put(mode, loaded);
            return loaded;
        } catch (Exception exception) {
            MinecraftClient.getInstance().getLogger().error("Could not load ThunderHack post effect " + id, exception);
            return null;
        }
    }

    public void setupShader(Shader shader, Object effect) {
        // Uniforms are declared in the 1.21.11 post_effect JSON pipeline.
    }

    public void reloadShaders() {
        processors.values().forEach(PostEffectProcessor::close);
        processors.clear();
    }

    public boolean fullNullCheck() {
        return MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null
                || MinecraftClient.getInstance().world == null;
    }

    public record RenderTask(Runnable task, Shader shader) {}

    public enum Shader {
        Default,
        Smoke,
        Gradient,
        Snow,
        Fade
    }
}

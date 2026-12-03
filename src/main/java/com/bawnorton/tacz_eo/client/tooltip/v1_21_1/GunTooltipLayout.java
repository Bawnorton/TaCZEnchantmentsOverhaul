package com.bawnorton.tacz_eo.client.tooltip.v1_21_1;

import com.bawnorton.tacz_eo.TACZEO;
import com.google.common.collect.MapMaker;
import com.mojang.datafixers.util.Either;
import com.tacz.guns.inventory.tooltip.GunTooltip;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = TACZEO.MOD_ID, value = Dist.CLIENT)
public final class GunTooltipLayout {
    private static final Map<Object, Section> BEFORE_PROMPT = new MapMaker().weakKeys().makeMap();

    private GunTooltipLayout() {
    }

    public static void placeBeforePrompt(Component line, Section section) {
        BEFORE_PROMPT.put(line, section);
    }

    public static void copyPlacement(Object original, Object replacement) {
        Section section = BEFORE_PROMPT.get(original);
        if (section != null) {
            BEFORE_PROMPT.put(replacement, section);
        }
    }

    @SubscribeEvent
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(GunBody.class, GunBody::renderer);
        event.register(SectionGap.class, gap -> gap);
    }

    public static void arrange(List<Either<FormattedText, TooltipComponent>> elements) {
        for (int i = 0; i < elements.size(); i++) {
            TooltipComponent visual = elements.get(i).right().orElse(null);
            if (visual instanceof GunTooltip) {
                ClientTooltipComponent renderer = ClientTooltipComponent.create(visual);
                if (renderer instanceof DetachableRows gun) {
                    arrange(elements, i, renderer, gun.tacz_eo$detachRows());
                }
                return;
            }
        }
    }

    private static void arrange(List<Either<FormattedText, TooltipComponent>> elements, int gunIndex, ClientTooltipComponent renderer, Rows rows) {
        Either<FormattedText, TooltipComponent> body = Either.right(new GunBody(renderer));
        elements.set(gunIndex, body);

        List<Either<FormattedText, TooltipComponent>> beforePrompt = new ArrayList<>();
        elements.removeIf(element -> {
            if (!element.map(BEFORE_PROMPT::containsKey, BEFORE_PROMPT::containsKey)) {
                return false;
            }
            beforePrompt.add(element);
            return true;
        });

        int insertion = elements.indexOf(body) + 1;
        Section previous = null;
        for (Either<FormattedText, TooltipComponent> line : beforePrompt) {
            Section section = line.map(BEFORE_PROMPT::get, BEFORE_PROMPT::get);
            elements.add(insertion, line);
            if (section != previous) {
                insertion = addGapBefore(elements, insertion);
            }
            previous = section;
            insertion++;
        }
        if (rows.prompt() != null) {
            elements.add(insertion, Either.left(rows.prompt()));
            insertion = addGapBefore(elements, insertion) + 1;
        }
        if (insertion < elements.size()) {
            addGapBefore(elements, insertion);
        }
        if (rows.pack() != null) {
            elements.add(Either.left(rows.pack()));
            addGapBefore(elements, elements.size() - 1);
        }
    }

    private static int addGapBefore(List<Either<FormattedText, TooltipComponent>> elements, int index) {
        if (index == 0 || isBlank(elements.get(index - 1)) || isBlank(elements.get(index))) {
            return index;
        }
        elements.add(index, Either.right(SectionGap.INSTANCE));
        return index + 1;
    }

    private static boolean isBlank(Either<FormattedText, TooltipComponent> element) {
        return element.map(text -> text.getString().isBlank(), component -> component == SectionGap.INSTANCE);
    }

    public enum Section {
        AFFIXES,
        ENCHANTMENTS
    }

    public interface DetachableRows {
        Rows tacz_eo$detachRows();
    }

    public record Rows(@Nullable Component prompt, @Nullable Component pack) {
    }

    private record GunBody(ClientTooltipComponent renderer) implements TooltipComponent {
    }

    private enum SectionGap implements TooltipComponent, ClientTooltipComponent {
        INSTANCE;

        @Override
        public int getHeight() {
            return 4;
        }

        @Override
        public int getWidth(Font font) {
            return 0;
        }
    }
}

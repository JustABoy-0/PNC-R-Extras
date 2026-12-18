package net.mcreator.usefulmod.pnctext;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.desht.pneumaticcraft.api.drone.IDrone;
import me.desht.pneumaticcraft.api.drone.IProgWidget;
import me.desht.pneumaticcraft.api.drone.ProgWidgetType;
import me.desht.pneumaticcraft.api.registry.PNCRegistries;
import me.desht.pneumaticcraft.common.drone.progwidgets.IJump;
import me.desht.pneumaticcraft.common.drone.progwidgets.ProgWidget;
import me.desht.pneumaticcraft.common.drone.progwidgets.ProgWidgetLabel;
import me.desht.pneumaticcraft.common.drone.progwidgets.ProgWidgetText;
import me.desht.pneumaticcraft.common.registry.ModProgWidgetTypes;
import me.desht.pneumaticcraft.common.variables.TextVariableParser;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@EventBusSubscriber(modid = "useful_mod")
public class ProgWidgetConditionText extends ProgWidget implements IJump {

    public enum Mode {
        EQUALS("=", "t1 = t2"),
        NOT_EQUALS("!=", "t1 != t2"),
        CONTAINS("contains", "t1 contains t2");

        public final String symbol;
        public final String label;

        Mode(String symbol, String label) {
            this.symbol = symbol;
            this.label = label;
        }

        public Mode next() {
            Mode[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    public static final MapCodec<ProgWidgetConditionText> CODEC = RecordCodecBuilder.mapCodec(inst ->
        baseParts(inst).and(
            Codec.STRING.optionalFieldOf("mode", Mode.EQUALS.name()).forGetter(w -> w.mode.name())
        ).apply(inst, (pos, modeName) -> {
            Mode m = Mode.EQUALS;
            try { m = Mode.valueOf(modeName); } catch (IllegalArgumentException ignored) {}
            return new ProgWidgetConditionText(pos, m);
        })
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ProgWidgetConditionText> STREAM_CODEC = StreamCodec.composite(
        PositionFields.STREAM_CODEC, ProgWidget::getPosition,
        ByteBufCodecs.STRING_UTF8, w -> w.mode.name(),
        (pos, modeName) -> {
            Mode m = Mode.EQUALS;
            try { m = Mode.valueOf(modeName); } catch (IllegalArgumentException ignored) {}
            return new ProgWidgetConditionText(pos, m);
        }
    );

    public static final ProgWidgetType<ProgWidgetConditionText> TYPE = ProgWidgetType.createType(
        ProgWidgetConditionText::new,
        CODEC,
        STREAM_CODEC
    );

    @SubscribeEvent
    public static void onRegisterProgWidgets(RegisterEvent event) {
        event.register(PNCRegistries.PROG_WIDGETS_KEY, helper ->
            helper.register(ResourceLocation.fromNamespaceAndPath("useful_mod", "condition_text"), TYPE)
        );
    }

    private Mode mode;

    public ProgWidgetConditionText() {
        this(PositionFields.DEFAULT, Mode.EQUALS);
    }

    public ProgWidgetConditionText(PositionFields pos, Mode mode) {
        super(pos);
        this.mode = mode;
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public void cycleMode() {
        this.mode = this.mode.next();
    }

    @Override
    public IProgWidget copyWidget() {
        return new ProgWidgetConditionText(getPosition(), this.mode);
    }

    @Override
    public ProgWidgetType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean hasStepInput() {
        return true;
    }

    @Override
    public ProgWidgetType<?> returnType() {
        return null;
    }

    @Override
    public WidgetDifficulty getDifficulty() {
        return WidgetDifficulty.MEDIUM;
    }

    @Override
    public DyeColor getColor() {
        return DyeColor.CYAN;
    }

    @Override
    public List<ProgWidgetType<?>> getParameters() {
        // Right-side slots: [0] = t1 (Text), [1] = t2 (Text), [2] = Jump label if true (Text)
        return List.of(
            ModProgWidgetTypes.TEXT.get(),
            ModProgWidgetTypes.TEXT.get(),
            ModProgWidgetTypes.TEXT.get()
        );
    }

    @Override
    public List<String> getPossibleJumpLocations() {
        IProgWidget[] params = getConnectedParameters();
        if (params != null && params.length > 2 && params[2] instanceof ProgWidgetText jumpLabel) {
            return List.of(jumpLabel.getString());
        }
        return Collections.emptyList();
    }

    @Override
    public IProgWidget getOutputWidget(IDrone drone, List<IProgWidget> allWidgets) {
        List<String> jumps = getPossibleJumpLocations();
        if (!jumps.isEmpty() && evaluate(drone)) {
            String targetName = jumps.get(0);
            for (IProgWidget w : allWidgets) {
                if (w instanceof ProgWidgetLabel lbl) {
                    IProgWidget[] lblParams = lbl.getConnectedParameters();
                    if (lblParams != null && lblParams.length > 0 && lblParams[0] instanceof ProgWidgetText lblText
                            && targetName.equals(lblText.getString())) {
                        return lbl;
                    }
                }
            }
        }
        return super.getOutputWidget(drone, allWidgets);
    }

    public boolean evaluate(IDrone drone) {
        IProgWidget[] params = getConnectedParameters();
        UUID ownerId = drone != null ? drone.getOwnerUUID() : null;

        String t1 = extractText(params, 0, ownerId);
        String t2 = extractText(params, 1, ownerId);

        return switch (this.mode) {
            case EQUALS -> t1.equals(t2);
            case NOT_EQUALS -> !t1.equals(t2);
            case CONTAINS -> t1.contains(t2);
        };
    }

    private static String extractText(IProgWidget[] params, int index, UUID ownerId) {
        if (params != null && index < params.length && params[index] instanceof ProgWidgetText textWidget) {
            String raw = textWidget.getString();
            return TextVariableParser.parseString(raw != null ? raw : "", ownerId);
        }
        return "";
    }

    @Override
    public ResourceLocation getTexture() {
        return ResourceLocation.fromNamespaceAndPath("useful_mod", "textures/progwidgets/condition_text_piece.png");
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        super.getTooltip(tooltip);
        tooltip.add(Component.literal("Condition: Text (" + mode.label + ")"));
        tooltip.add(Component.literal("Slot 1 (Right): Text t1 (supports ${&var})"));
        tooltip.add(Component.literal("Slot 2 (Right): Text t2 (supports ${&var})"));
        tooltip.add(Component.literal("Slot 3 (Right): Jump label if true"));
        tooltip.add(Component.literal("Right-click in Programmer to cycle mode"));
    }

    @Override
    public List<Component> getExtraStringInfo() {
        return List.of(Component.literal(mode.label));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProgWidgetConditionText that)) return false;
        return baseEquals(that) && mode == that.mode;
    }

    @Override
    public int hashCode() {
        return Objects.hash(baseHashCode(), mode);
    }
}

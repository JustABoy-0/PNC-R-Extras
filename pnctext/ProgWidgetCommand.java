package net.mcreator.usefulmod.pnctext;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.desht.pneumaticcraft.api.drone.IDrone;
import me.desht.pneumaticcraft.api.drone.IProgWidget;
import me.desht.pneumaticcraft.api.drone.ProgWidgetType;
import me.desht.pneumaticcraft.api.registry.PNCRegistries;
import me.desht.pneumaticcraft.common.drone.progwidgets.ProgWidget;
import me.desht.pneumaticcraft.common.drone.progwidgets.ProgWidgetText;
import me.desht.pneumaticcraft.common.registry.ModProgWidgetTypes;
import me.desht.pneumaticcraft.common.variables.TextVariableParser;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.DyeColor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = "useful_mod")
public class ProgWidgetCommand extends ProgWidget {

    public static final MapCodec<ProgWidgetCommand> CODEC = RecordCodecBuilder.mapCodec(inst ->
        baseParts(inst).apply(inst, ProgWidgetCommand::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ProgWidgetCommand> STREAM_CODEC = StreamCodec.composite(
        PositionFields.STREAM_CODEC, ProgWidget::getPosition,
        ProgWidgetCommand::new
    );

    public static final ProgWidgetType<ProgWidgetCommand> TYPE = ProgWidgetType.createType(
        ProgWidgetCommand::new,
        CODEC,
        STREAM_CODEC
    );

    @SubscribeEvent
    public static void onRegisterProgWidgets(RegisterEvent event) {
        event.register(PNCRegistries.PROG_WIDGETS_KEY, helper ->
            helper.register(ResourceLocation.fromNamespaceAndPath("useful_mod", "command"), TYPE)
        );
    }

    public ProgWidgetCommand() {
        this(PositionFields.DEFAULT);
    }

    public ProgWidgetCommand(PositionFields pos) {
        super(pos);
    }

    @Override
    public IProgWidget copyWidget() {
        return new ProgWidgetCommand(getPosition());
    }

    @Override
    public ProgWidgetType<?> getType() {
        return TYPE;
    }

    @Override
    protected boolean hasBlacklist() {
        return false;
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
        return DyeColor.PURPLE;
    }

    @Override
    public List<ProgWidgetType<?>> getParameters() {
        // Same size as Go To Location (64x32) with 1 right-side Text input slot
        return List.of(ModProgWidgetTypes.TEXT.get());
    }

    @Override
    public Goal getWidgetAI(IDrone drone, IProgWidget widget) {
        return new Goal() {
            private boolean executed = false;

            @Override
            public boolean canUse() {
                if (executed) return false;
                executed = true;
                runDroneCommand(drone);
                return false;
            }
        };
    }

    private void runDroneCommand(IDrone drone) {
        if (!(drone.getDroneLevel() instanceof ServerLevel serverLevel)) return;

        IProgWidget[] params = getConnectedParameters();
        if (params == null || params.length == 0 || !(params[0] instanceof ProgWidgetText textWidget)) return;

        String raw = textWidget.getString();
        if (raw == null || raw.isBlank()) return;

        UUID ownerId = drone.getOwnerUUID();
        String expanded = TextVariableParser.parseString(raw, ownerId)
            .replaceAll("(-?\\d+),\\s*(-?\\d+),\\s*(-?\\d+)", "$1 $2 $3")
            .trim();

        if (expanded.startsWith("/")) {
            expanded = expanded.substring(1).trim();
        }
        if (expanded.isEmpty()) return;

        CommandSourceStack src = drone.getFakePlayer()
            .createCommandSourceStack()
            .withLevel(serverLevel)
            .withPosition(drone.getDronePos())
            .withPermission(2)
            .withSuppressedOutput();

        serverLevel.getServer().getCommands().performPrefixedCommand(src, expanded);
    }

    @Override
    public ResourceLocation getTexture() {
        return ResourceLocation.fromNamespaceAndPath("useful_mod", "textures/progwidgets/command_piece.png");
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        super.getTooltip(tooltip);
        tooltip.add(Component.literal("Runs a command as the Drone (at Drone's position)"));
        tooltip.add(Component.literal("Slot 1 (Right): Command text (supports ${#var}, ${%var}, ${&var}, ${&&var})"));
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof ProgWidgetCommand that && baseEquals(that));
    }

    @Override
    public int hashCode() {
        return baseHashCode();
    }
}

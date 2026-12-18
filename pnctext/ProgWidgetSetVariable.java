package net.mcreator.usefulmod.pnctext;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.desht.pneumaticcraft.api.drone.IDrone;
import me.desht.pneumaticcraft.api.drone.IProgWidget;
import me.desht.pneumaticcraft.api.drone.ProgWidgetType;
import me.desht.pneumaticcraft.api.registry.PNCRegistries;
import me.desht.pneumaticcraft.common.drone.progwidgets.ProgWidget;
import me.desht.pneumaticcraft.common.drone.progwidgets.ProgWidgetText;
import me.desht.pneumaticcraft.common.registry.ModProgWidgetTypes;
import me.desht.pneumaticcraft.common.variables.GlobalVariableHelper;
import me.desht.pneumaticcraft.common.variables.TextVariableParser;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.DyeColor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@EventBusSubscriber(modid = "useful_mod")
public class ProgWidgetSetVariable extends ProgWidget {

    public enum OpMode {
        ADD("+", "Add (+)"),
        SUBTRACT("-", "Subtract (-)"),
        MULTIPLY("*", "Multiply (*)"),
        DIVIDE("/", "Divide (/)"),
        SET("=", "Set (=)"),
        RESET("reset", "Reset");

        public final String symbol;
        public final String label;

        OpMode(String symbol, String label) {
            this.symbol = symbol;
            this.label = label;
        }

        public OpMode next() {
            OpMode[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    public static final MapCodec<ProgWidgetSetVariable> CODEC = RecordCodecBuilder.mapCodec(inst ->
        baseParts(inst).and(
            Codec.STRING.optionalFieldOf("op_mode", OpMode.ADD.name()).forGetter(w -> w.opMode.name())
        ).apply(inst, (pos, modeName) -> {
            OpMode m = OpMode.ADD;
            try { m = OpMode.valueOf(modeName); } catch (IllegalArgumentException ignored) {}
            return new ProgWidgetSetVariable(pos, m);
        })
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ProgWidgetSetVariable> STREAM_CODEC = StreamCodec.composite(
        PositionFields.STREAM_CODEC, ProgWidget::getPosition,
        ByteBufCodecs.STRING_UTF8, w -> w.opMode.name(),
        (pos, modeName) -> {
            OpMode m = OpMode.ADD;
            try { m = OpMode.valueOf(modeName); } catch (IllegalArgumentException ignored) {}
            return new ProgWidgetSetVariable(pos, m);
        }
    );

    public static final ProgWidgetType<ProgWidgetSetVariable> TYPE = ProgWidgetType.createType(
        ProgWidgetSetVariable::new,
        CODEC,
        STREAM_CODEC
    );

    @SubscribeEvent
    public static void onRegisterProgWidgets(RegisterEvent event) {
        event.register(PNCRegistries.PROG_WIDGETS_KEY, helper ->
            helper.register(ResourceLocation.fromNamespaceAndPath("useful_mod", "set_variable"), TYPE)
        );
    }

    private OpMode opMode;

    public ProgWidgetSetVariable() {
        this(PositionFields.DEFAULT, OpMode.ADD);
    }

    public ProgWidgetSetVariable(PositionFields pos, OpMode opMode) {
        super(pos);
        this.opMode = opMode;
    }

    public OpMode getOpMode() { return opMode; }
    public void setOpMode(OpMode opMode) { this.opMode = opMode; }
    public void cycleOpMode() { this.opMode = this.opMode.next(); }

    @Override
    public IProgWidget copyWidget() { return new ProgWidgetSetVariable(getPosition(), this.opMode); }

    @Override
    public ProgWidgetType<?> getType() { return TYPE; }

    @Override
    protected boolean hasBlacklist() { return false; }

    @Override
    public boolean hasStepInput() { return true; }

    @Override
    public ProgWidgetType<?> returnType() { return null; }

    @Override
    public WidgetDifficulty getDifficulty() { return WidgetDifficulty.MEDIUM; }

    @Override
    public DyeColor getColor() { return DyeColor.LIGHT_BLUE; }

    @Override
    public List<ProgWidgetType<?>> getParameters() {
        return List.of(
            ModProgWidgetTypes.TEXT.get(),
            ModProgWidgetTypes.TEXT.get(),
            ModProgWidgetTypes.TEXT.get()
        );
    }

    @Override
    public Goal getWidgetAI(IDrone drone, IProgWidget widget) {
        return new Goal() {
            private boolean executed = false;

            @Override
            public boolean canUse() {
                if (executed) return false;
                executed = true;
                executeOperation(drone);
                return false;
            }
        };
    }

    private void executeOperation(IDrone drone) {
        if (!(drone.getDroneLevel() instanceof ServerLevel serverLevel)) return;

        IProgWidget[] params = getConnectedParameters();
        if (params == null || params.length < 3) return;

        UUID ownerId = drone.getOwnerUUID();
        String rawI1 = getRawText(params, 0);
        String rawI2 = getRawText(params, 1);
        String rawTarget = getRawText(params, 2).trim();
        if (rawTarget.isEmpty()) return;

        String targetVar = rawTarget;
        if (targetVar.startsWith("${") && targetVar.endsWith("}") && targetVar.length() > 3) {
            targetVar = targetVar.substring(2, targetVar.length() - 1).trim();
        }

        String val1 = TextVariableParser.parseString(rawI1, ownerId);
        String val2 = TextVariableParser.parseString(rawI2, ownerId);

        if (targetVar.startsWith("&")) {
            String resultText = computeText(val1, val2, this.opMode);
            TextVarSavedData data = TextVarSavedData.get(serverLevel);
            data.setVar(ownerId, targetVar, resultText);
            for (ServerPlayer sp : serverLevel.getServer().getPlayerList().getPlayers()) {
                TextVarNetwork.syncToPlayer(sp, data);
            }
        } else {
            if (!targetVar.startsWith("#") && !targetVar.startsWith("%")) {
                targetVar = "#" + targetVar;
            }
            BlockPos resultPos = computeCoord(val1, val2, this.opMode);
            GlobalVariableHelper.getInstance().setPos(ownerId, targetVar, resultPos);
        }
    }

    private static String computeText(String s1, String s2, OpMode mode) {
        return switch (mode) {
            case ADD -> s1 + s2;
            case SUBTRACT -> s2.isEmpty() ? s1 : s1.replace(s2, "");
            case MULTIPLY -> {
                int count = parseSafeInt(s2.trim(), 1);
                yield count <= 0 ? "" : s1.repeat(Math.min(count, 64));
            }
            case DIVIDE -> {
                int div = parseSafeInt(s2.trim(), 1);
                if (div <= 1 || s1.isEmpty()) yield s1;
                yield s1.substring(0, s1.length() / div);
            }
            case SET -> !s1.isEmpty() ? s1 : s2;
            case RESET -> "";
        };
    }

    private static BlockPos computeCoord(String s1, String s2, OpMode mode) {
        if (mode == OpMode.RESET) return BlockPos.ZERO;
        if (mode == OpMode.SET) {
            String chosen = !s1.trim().isEmpty() ? s1 : s2;
            return parseCoordOrScalar(chosen, BlockPos.ZERO);
        }

        BlockPos p1 = parseCoordOrScalar(s1, BlockPos.ZERO);
        BlockPos p2 = parseCoordOrScalar(s2, (mode == OpMode.MULTIPLY || mode == OpMode.DIVIDE) ? new BlockPos(1, 1, 1) : BlockPos.ZERO);

        return switch (mode) {
            case ADD -> new BlockPos(p1.getX() + p2.getX(), p1.getY() + p2.getY(), p1.getZ() + p2.getZ());
            case SUBTRACT -> new BlockPos(p1.getX() - p2.getX(), p1.getY() - p2.getY(), p1.getZ() - p2.getZ());
            case MULTIPLY -> new BlockPos(p1.getX() * p2.getX(), p1.getY() * p2.getY(), p1.getZ() * p2.getZ());
            case DIVIDE -> new BlockPos(
                p2.getX() != 0 ? p1.getX() / p2.getX() : p1.getX(),
                p2.getY() != 0 ? p1.getY() / p2.getY() : p1.getY(),
                p2.getZ() != 0 ? p1.getZ() / p2.getZ() : p1.getZ()
            );
            default -> p1;
        };
    }

    private static BlockPos parseCoordOrScalar(String input, BlockPos fallback) {
        if (input == null || input.trim().isEmpty()) return fallback;
        String[] parts = input.trim().replace(",", " ").split("\\s+");
        try {
            if (parts.length == 1) {
                int n = Integer.parseInt(parts[0]);
                return new BlockPos(n, n, n);
            } else if (parts.length >= 3) {
                return new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            }
        } catch (NumberFormatException ignored) {}
        return fallback;
    }

    private static int parseSafeInt(String s, int fallback) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return fallback; }
    }

    private static String getRawText(IProgWidget[] params, int index) {
        if (params != null && index < params.length && params[index] instanceof ProgWidgetText textWidget) {
            String s = textWidget.getString();
            return s != null ? s : "";
        }
        return "";
    }

    @Override
    public ResourceLocation getTexture() {
        return ResourceLocation.fromNamespaceAndPath("useful_mod", "textures/progwidgets/setvar_piece.png");
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        super.getTooltip(tooltip);
        tooltip.add(Component.literal("Set Variable (" + opMode.label + ")"));
        tooltip.add(Component.literal("Slot 1 (Right): Input 1 (text, number, or ${var})"));
        tooltip.add(Component.literal("Slot 2 (Right): Input 2 (text, number, or ${var})"));
        tooltip.add(Component.literal("Slot 3 (Right): Target variable (#pos, %pos, &txt, &&txt)"));
        tooltip.add(Component.literal("Right-click in Programmer to cycle operation"));
    }

    @Override
    public List<Component> getExtraStringInfo() {
        return List.of(Component.literal(opMode.label));
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof ProgWidgetSetVariable that && baseEquals(that) && opMode == that.opMode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(baseHashCode(), opMode);
    }
}

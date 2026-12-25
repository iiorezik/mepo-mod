package mepo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class MepoMod implements ModInitializer {
    public static EntityType<MeepoEntity> MEEPO;
    public static SoundEvent VOICE;

    public static Identifier id(String path) {
        return Identifier.of("mepo", path);
    }

    @Override
    public void onInitialize() {
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id("meepo"));
        MEEPO = Registry.register(Registries.ENTITY_TYPE, key,
                EntityType.Builder.create(MeepoEntity::new, SpawnGroup.MONSTER)
                        .dimensions(0.8f, 1.8f)
                        .maxTrackingRange(10)
                        .disableSaving() // не сохраняются: после перезахода спавнер создаст их заново
                        .build(key));
        FabricDefaultAttributeRegistry.register(MEEPO, MeepoEntity.attributes());
        VOICE = Registry.register(Registries.SOUND_EVENT, id("voice"), SoundEvent.of(id("voice")));

        PayloadTypeRegistry.playS2C().register(ScreamPayload.ID, ScreamPayload.CODEC);
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity player && source.getAttacker() instanceof MeepoEntity) {
                ServerPlayNetworking.send(player, new ScreamPayload());
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(MeepoSpawner::tick);
    }
}

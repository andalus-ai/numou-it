package tech.kayys.numou.it.itsm.service.application;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

class ServiceCommandsTest {
    @Test void commandCapturesExternalReferenceWithoutOwningExternalAsset() {
        var command=new ServiceCommands.AddRelationship(UUID.randomUUID(),
            tech.kayys.numou.it.itsm.service.ConfigurationNodeType.ASSET_REFERENCE,
            UUID.randomUUID(),null,tech.kayys.numou.it.itsm.service.ConfigurationRelationshipType.HOSTED_ON,0,"key");
        assertThat(command.targetType()).isEqualTo(tech.kayys.numou.it.itsm.service.ConfigurationNodeType.ASSET_REFERENCE);
    }
}
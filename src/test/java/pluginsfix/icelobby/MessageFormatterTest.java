package pluginsfix.icelobby;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.junit.jupiter.api.Test;
import pluginsfix.icelobby.config.MessageService;

import static org.assertj.core.api.Assertions.assertThat;

class MessageFormatterTest {

    @Test
    void formatsHexAndDisablesItalic() {
        Component component = MessageService.format("&#00BDFF&lICEWORLD &8| &fЧат в лобби отключён.");
        assertThat(component).isNotNull();
        assertThat(component.decoration(TextDecoration.ITALIC)).isEqualTo(TextDecoration.State.FALSE);
    }
}

package com.ar.laboratory.debezium;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el mapeo al envelope de Debezium: INSERT→c, UPDATE→u (con before y after), DELETE→d
 * (con after null).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class DebeziumTest {

    private final SourceDb db = new SourceDb();
    private final DebeziumConnector connector = new DebeziumConnector(db);

    @Test
    void mapeaLasOperacionesAlEnvelopeDeDebezium() {
        db.insert("P1", "Teclado", 1500);
        db.update("P1", "Teclado", 1300);
        db.delete("P1");

        connector.captureOnce();
        var events = connector.topic();

        assertThat(events).extracting(DebeziumConnector.DebeziumEvent::op)
                .containsExactly("c", "u", "d");
        // el UPDATE trae before y after
        assertThat(events.get(1).before()).contains("1500");
        assertThat(events.get(1).after()).contains("1300");
        // el DELETE no tiene after
        assertThat(events.get(2).after()).isNull();
    }
}

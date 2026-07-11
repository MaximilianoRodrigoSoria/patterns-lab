package com.ar.laboratory.eventsourcing.domain;

import com.ar.laboratory.eventsourcing.store.EventStore;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifica la mecánica de event sourcing: el estado se deriva por replay, el log es la
 * fuente de verdad, y se puede reconstruir el estado en una versión pasada (time-travel).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class AccountServiceTest {

    private final AccountService service = new AccountService(new EventStore());

    @Test
    void elEstadoSeDerivaReproduciendoLosEventos() {
        String id = service.open("Maxi");     // v1
        service.deposit(id, 50000);           // v2  (+$500)
        service.withdraw(id, 20000);          // v3  (-$200)

        AccountView state = service.state(id);
        assertThat(state.owner()).isEqualTo("Maxi");
        assertThat(state.balanceCents()).isEqualTo(30000);
        assertThat(state.balanceLabel()).isEqualTo("$300.00");
        assertThat(state.version()).isEqualTo(3);
    }

    @Test
    void elLogDeEventosEsLaFuenteDeVerdad() {
        String id = service.open("Ana");
        service.deposit(id, 10000);

        assertThat(service.history(id))
                .extracting(e -> e.type())
                .containsExactly("AccountOpened", "MoneyDeposited");
    }

    @Test
    void permiteViajarEnElTiempoAUnaVersionPasada() {
        String id = service.open("Leo");      // v1
        service.deposit(id, 50000);           // v2  saldo $500
        service.withdraw(id, 20000);          // v3  saldo $300

        AccountView enV2 = service.stateAt(id, 2);
        assertThat(enV2.balanceCents()).isEqualTo(50000); // como estaba en la versión 2
        assertThat(service.state(id).balanceCents()).isEqualTo(30000); // estado actual
    }

    @Test
    void rechazaExtraccionSinSaldo() {
        String id = service.open("Sol");
        service.deposit(id, 10000);

        assertThatThrownBy(() -> service.withdraw(id, 99999))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Saldo insuficiente");
    }
}

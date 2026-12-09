package com.openstore.auth.application.port.out;

import java.time.Duration;

public interface TokenPort {

    String emitir(Long usuarioId, String username, Long tiendaId, String rol, Duration vigencia);
}

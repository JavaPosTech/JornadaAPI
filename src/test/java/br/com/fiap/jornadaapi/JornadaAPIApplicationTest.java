package br.com.fiap.jornadaapi;

import br.com.fiap.jornadaapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class JornadaAPIApplicationTest extends AbstractControllerTest {

    @Test
    void healthTest() throws Exception {
        testGet("/actuator/health");
    }
}
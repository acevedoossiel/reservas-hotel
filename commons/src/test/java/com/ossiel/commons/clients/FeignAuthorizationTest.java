package com.ossiel.commons.clients;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.cloud.openfeign.FeignClientFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;

class FeignAuthorizationTest {

    @EnableFeignClients(clients = {HuespedClient.class, HabitacionClient.class, ReservaClient.class})
    static class Clientes {}

    @AfterEach
    void limpiarPeticion() {
        RequestContextHolder.resetRequestAttributes();
    }

    @ParameterizedTest
    @ValueSource(strings = {"huespedes", "habitaciones", "reservas"})
    void reenviaSoloElBearerDeLaPeticionActual(String servicio) {
        try (var contexto = new AnnotationConfigApplicationContext(Clientes.class, FeignAutoConfiguration.class)) {
            var interceptor = contexto.getBean(FeignClientFactory.class)
                    .getInstance(servicio, RequestInterceptor.class);
            assertThat(interceptor).isNotNull();

            var entrada = new MockHttpServletRequest();
            entrada.addHeader("Authorization", "Bearer prueba");
            RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(entrada));
            var salida = new RequestTemplate();
            interceptor.apply(salida);
            assertThat(salida.headers().get("Authorization")).containsExactly("Bearer prueba");

            RequestContextHolder.resetRequestAttributes();
            var sinPeticion = new RequestTemplate();
            interceptor.apply(sinPeticion);
            assertThat(sinPeticion.headers()).doesNotContainKey("Authorization");
        }
    }
}

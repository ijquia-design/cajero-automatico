package com.poligran.cajeroautomatico;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class IntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void disponibilidadDevuelveMensaje() throws Exception {
        mockMvc.perform(get("/api/cajero/disponibilidad"))
                .andExpect(status().isOk())
                .andExpect(content().string("Todos los billetes están disponibles"));
    }

    @Test
    void loginExitosoConCredencialesCorrectas() throws Exception {
        mockMvc.perform(post("/api/login?documento=123456789&pin=1234"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Login exitoso")));
    }

    @Test
    void loginFallaConCredencialesInvalidas() throws Exception {
        mockMvc.perform(post("/api/login?documento=123456789&pin=0000"))
                .andExpect(status().isBadRequest());
    }
}

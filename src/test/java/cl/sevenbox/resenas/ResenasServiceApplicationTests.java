package cl.sevenbox.resenas;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.sevenbox.resenas.security.JwtService;
import cl.sevenbox.resenas.service.PeliculaClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ResenasServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private PeliculaClient peliculaClient;

    @Test
    void reviewsCrudAndPermissionsShouldWork() throws Exception {
        when(peliculaClient.existsById(1L)).thenReturn(true);
        when(peliculaClient.existsById(999L)).thenReturn(false);

        String userToken = jwtService.generateToken("usuario", "ROLE_USER");
        String otherToken = jwtService.generateToken("otro_cinefilo", "ROLE_USER");
        String adminToken = jwtService.generateToken("admin", "ROLE_ADMIN");

        mockMvc.perform(get("/api/peliculas/999/resenas")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNotFound());

        MvcResult created = mockMvc.perform(post("/api/peliculas/1/resenas")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comentario\":\"Excelente película\",\"puntuacion\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.esMia").value(true))
                .andReturn();

        long resenaId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/resenas/" + resenaId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comentario\":\"Intento ajeno\",\"puntuacion\":1}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/resenas/" + resenaId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/resenas/" + resenaId)
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comentario\":\"Editada por autor\",\"puntuacion\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comentario").value("Editada por autor"));

        mockMvc.perform(delete("/api/resenas/" + resenaId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }
}

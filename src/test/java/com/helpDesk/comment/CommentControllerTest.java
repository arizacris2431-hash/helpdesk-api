package com.helpDesk.comment;

import com.helpDesk.category.entity.Category;
import com.helpDesk.category.repository.CategoryRepository;
import com.helpDesk.comment.repository.CommentRepository;
import com.helpDesk.ticket.entity.Priority;
import com.helpDesk.ticket.entity.Ticket;
import com.helpDesk.ticket.entity.Type;
import com.helpDesk.ticket.repository.TicketRepository;
import com.helpDesk.user.entity.Role;
import com.helpDesk.user.entity.User;
import com.helpDesk.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class CommentControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CommentRepository commentRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private TicketRepository ticketRepository;
    @Autowired private CategoryRepository categoryRepository;




    @Test
    @WithMockUser(username = "ana@test.com", roles = "CLIENTE")
    void clienteDuenoPuedeComentarPublico () throws Exception {

        User ana = crearCliente();
        Ticket ticketDeAna = crearTicket(ana);

        mockMvc.perform(post("/api/v1/tickets/{ticketId}/comments", ticketDeAna.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "content": "Para continuar con la gestion de su caso es necesario que remita la siguiente informacion ..........",
                            "annotationType": "PUBLICO"
                        }
                        """))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.createdByName").value("Ana"))
                .andExpect(jsonPath("$.annotationType").value("PUBLICO"));

    }

    @Test
    @WithMockUser(username = "ana@test.com", roles = "CLIENTE")
    void clienteNoPuedeCrearComentarioInterno () throws Exception {

        User ana = crearCliente();
        Ticket ticket = crearTicket(ana);

        mockMvc.perform(post("/api/v1/tickets/{ticketId}/comments", ticket.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "content": "Adjunto informacion solicitada. Cuanto tiempo hay de respuesta ..........",
                            "annotationType": "INTERNO"
                        }
                        """))

                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Los clientes solo pueden crear comentarios públicos"));

        // Valor esperado 0 porque estamos probando que un Cliente NO puede crear
        // comentarios INTERNOS por tanto no deberia gaurdarse NINGUNO
        assertEquals(0, commentRepository.count());

    }

    @Test
    @WithMockUser(username = "cristian@test.com", roles = "AGENTE")
    void agenteComentaTicketCliente () throws Exception {

        userRepository.save(new User("Cristian", "cristian@test.com", "X", Role.AGENTE));
        User anaCliente = crearCliente();

        Ticket ticketAna = crearTicket(anaCliente);

        mockMvc.perform(post("/api/v1/tickets/{ticketId}/comments", ticketAna.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "content": "Su caso esta en validacion. Por favor confirme la siguiente informacion para ..........",
                            "annotationType": "INTERNO"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdByName").value("Cristian"));
    }


    private User crearCliente () {
        return userRepository.save(new User("Ana", "ana@test.com", "X", Role.CLIENTE));
    }

    private Ticket crearTicket (User usuario) {
        Category category = categoryRepository.save(new Category("Redes"));
        return ticketRepository.save(new Ticket("Ticket de prueba", "Descripcion de prueba larga", Type.INCIDENTE, Priority.ALTA, usuario, category));
    }

}

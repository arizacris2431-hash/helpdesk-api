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

        User ana  = userRepository.save(new User("Ana", "ana@test.com", "X", Role.CLIENTE));
        Category category =  categoryRepository.save(new Category("Redes"));
        Ticket ticketAna = ticketRepository.save(new Ticket("Ticket de prueba", "Descripcion de prueba larga", Type.INCIDENTE, Priority.ALTA, ana, category));


        mockMvc.perform(post("/api/v1/tickets/{ticketId}/comments", ticketAna.getId())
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

}

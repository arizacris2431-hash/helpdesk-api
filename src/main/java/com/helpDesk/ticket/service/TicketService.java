package com.helpDesk.ticket.service;

import com.helpDesk.category.entity.Category;
import com.helpDesk.category.repository.CategoryRepository;
import com.helpDesk.common.ForbiddenException;
import com.helpDesk.common.ResourceNotFoundException;
import com.helpDesk.security.CurrentUserService;
import com.helpDesk.ticket.dto.AssignTicketRequest;
import com.helpDesk.ticket.dto.TicketRequest;
import com.helpDesk.ticket.dto.TicketResponse;
import com.helpDesk.ticket.dto.UpdateStatusRequest;
import com.helpDesk.ticket.entity.Ticket;
import com.helpDesk.ticket.mapper.TicketMapper;
import com.helpDesk.ticket.repository.TicketRepository;
import com.helpDesk.user.entity.Role;
import com.helpDesk.user.entity.User;
import com.helpDesk.common.BusinessRuleViolationException;
import com.helpDesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final TicketMapper ticketMapper;
    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;

    public TicketResponse createTicket (TicketRequest request) {

        User user = currentUserService.getCurrentUser();

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("La categoria con ID no se encontro"));


        Ticket ticket = ticketMapper.toEntity(request, user, category);

        Ticket saveTicket = ticketRepository.save(ticket);

        return ticketMapper.toResponse(saveTicket);

    }

    public List<TicketResponse> getAllTickets () {

        return ticketRepository.findAll()
                .stream()
                .map(ticketMapper::toResponse)
                .toList();
    }


    public TicketResponse getTicketById (Long ticketId) {

        User user = currentUserService.getCurrentUser();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("El ticket con ID " + ticketId + " no se encontro"));

        if (!ticket.canBeAccessBy(user)) {
            throw new ResourceNotFoundException("No es posible mostrar informacion del ticket. No eres dueno de ese ticket");
        }

        return ticketMapper.toResponse(ticket);

    }


    @Transactional
    public TicketResponse updateTicket (TicketRequest newTicket, Long ticketId) {

        User user = currentUserService.getCurrentUser();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("El ticket con ID  " + ticketId + " no se encontro"));

        if (!ticket.canBeAccessBy(user)) {
            throw new BusinessRuleViolationException("No es posible modificar el ticket. No tiene permisos");
        }

        Category category = categoryRepository.findById(newTicket.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("La categoria con ID no se encontro"));


        ticket.updateDetails(newTicket.title(), newTicket.description(), newTicket.type(), newTicket.priority(), category);

        return ticketMapper.toResponse(ticket);

    }

    public List<TicketResponse> getMyTickets () {

        User user = currentUserService.getCurrentUser();

        if (!Role.CLIENTE.equals(user.getRole())) {
            throw new ForbiddenException("Solo los clientes pueden consultar sus propios tickets.");
        }

        return ticketRepository.findByCreatedById(user.getId())
                .stream()
                .map(ticketMapper::toResponse)
                .toList();
    }

    public List<TicketResponse> getAssignedTickets () {

        User user = currentUserService.getCurrentUser();

        if (!Role.AGENTE.equals(user.getRole())) {
            throw new ForbiddenException("Solo los agentes pueden consultar sus propios tickets.");
        }

        return ticketRepository.findByAssignedToId(user.getId())
                .stream()
                .map(ticketMapper::toResponse)
                .toList();
    }

    @Transactional
    public TicketResponse assignTicket (AssignTicketRequest request, Long id) {

        User user = currentUserService.getCurrentUser();

        if (Role.CLIENTE.equals(user.getRole())) {
            throw new ForbiddenException("El usuario actual es Cliente. No es posible asignar ticket.");
        }

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket no encontrado"));

        User agente = userRepository.findById(request.agentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agente no encontrado"));

        ticket.assignTo(agente);

        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public TicketResponse updateChangeStatus (UpdateStatusRequest request, Long id) {

        User user = currentUserService.getCurrentUser();

        if (Role.CLIENTE.equals(user.getRole())) {
            throw new ForbiddenException("El usuario actual es Cliente. No es posible actualizar estado de ticket.");
        }

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket no encontrado"));

        ticket.changeStatus(request.status());

        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public TicketResponse cancelTicket (Long id) {

        User user = currentUserService.getCurrentUser();

        if (!Role.CLIENTE.equals(user.getRole())) {
            throw new ForbiddenException("Solo los clientes pueden cancelar tickets");
        }

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket no encontrado"));

        if(!ticket.canBeAccessBy(user)) {
            throw new ForbiddenException("No tienes permisos para cancelar este ticket");
        }

        ticket.cancel();

        return ticketMapper.toResponse(ticket);

    }


}

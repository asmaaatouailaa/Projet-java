package com.asmaa.data;

import com.asmaa.entities.Event;
import com.asmaa.entities.enums.EventCategory;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.repositories.EventRepository;
import com.vaadin.flow.data.provider.AbstractDataProvider;
import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.data.provider.QuerySortOrder;
import com.vaadin.flow.data.provider.SortDirection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.stream.Stream;

public class EventDataProvider extends AbstractDataProvider<Event, EventFilter> {

    private final EventRepository eventRepository;
    private EventFilter filter;

    public EventDataProvider(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public void setFilter(EventFilter filter) {
        this.filter = filter;
        refreshAll();
    }

    @Override
    public Stream<Event> fetch(Query<Event, EventFilter> query) {
        Specification<Event> spec = buildSpecification(filter);
        
        // Convertir les QuerySortOrder en Sort de Spring Data
        Sort sort = buildSort(query.getSortOrders());
        
        // Calculer la page
        int page = query.getPage();
        int pageSize = query.getPageSize();
        Pageable pageable = PageRequest.of(page, pageSize, sort);
        
        // Récupérer les données paginées
        Page<Event> eventPage = eventRepository.findAll(spec, pageable);
        
        return eventPage.getContent().stream();
    }

    @Override
    public int size(Query<Event, EventFilter> query) {
        Specification<Event> spec = buildSpecification(filter);
        return (int) eventRepository.count(spec);
    }

    @Override
    public boolean isInMemory() {
        return false; // Pagination serveur-side, pas en mémoire
    }

    private Specification<Event> buildSpecification(EventFilter filter) {
        if (filter == null) {
            return Specification.where(null);
        }

        Specification<Event> spec = Specification.where(null);

        if (filter.getSearchText() != null && !filter.getSearchText().isEmpty()) {
            String search = "%" + filter.getSearchText().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> 
                cb.or(
                    cb.like(cb.lower(root.get("titre")), search),
                    cb.like(cb.lower(root.get("lieu")), search),
                    cb.like(cb.lower(root.get("ville")), search)
                )
            );
        }

        if (filter.getCategory() != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("categorie"), filter.getCategory())
            );
        }

        if (filter.getStatus() != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("statut"), filter.getStatus())
            );
        }

        if (filter.getOrganizerId() != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("organisateur").get("id"), filter.getOrganizerId())
            );
        }

        return spec;
    }

    private Sort buildSort(List<QuerySortOrder> sortOrders) {
        if (sortOrders == null || sortOrders.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "dateCreation");
        }

        List<Sort.Order> orders = sortOrders.stream()
            .map(order -> {
                Sort.Direction direction = order.getDirection() == SortDirection.ASCENDING 
                    ? Sort.Direction.ASC 
                    : Sort.Direction.DESC;
                return new Sort.Order(direction, order.getSorted());
            })
            .toList();

        return Sort.by(orders);
    }
}


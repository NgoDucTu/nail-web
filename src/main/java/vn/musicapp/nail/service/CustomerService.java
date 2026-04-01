package vn.musicapp.nail.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.musicapp.nail.dto.request.CustomerRequest;
import vn.musicapp.nail.dto.response.CustomerResponse;
import vn.musicapp.nail.dto.response.SessionHistoryResponse;
import vn.musicapp.nail.entity.Customer;
import vn.musicapp.nail.entity.SessionHistory;
import vn.musicapp.nail.exception.ApiException;
import vn.musicapp.nail.exception.ErrorCode;
import vn.musicapp.nail.repository.CustomerRepository;
import vn.musicapp.nail.repository.SessionHistoryRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final SessionHistoryRepository historyRepository;

    @Transactional(readOnly = true)
    public List<CustomerResponse> search(String keyword) {
        List<Customer> customers = (keyword == null || keyword.isBlank())
                ? customerRepository.findAll()
                : customerRepository.search(keyword);
        return customers.stream().map(this::toResponse).toList();
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        Customer customer = Customer.builder()
                .name(request.getName()).phone(request.getPhone()).email(request.getEmail())
                .build();
        return toResponse(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<SessionHistoryResponse> getHistory(String customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ApiException(ErrorCode.CUSTOMER_NOT_FOUND, "Customer not found: " + customerId);
        }
        return historyRepository.findByCustomerIdOrderByUsedAtDesc(customerId)
                .stream().map(this::toHistoryResponse).toList();
    }

    private CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId()).name(c.getName()).phone(c.getPhone())
                .email(c.getEmail()).createdAt(c.getCreatedAt()).build();
    }

    private SessionHistoryResponse toHistoryResponse(SessionHistory h) {
        return SessionHistoryResponse.builder()
                .id(h.getId())
                .sessionId(h.getSession() != null ? h.getSession().getId() : null)
                .categoryName(h.getCategory() != null ? h.getCategory().getName() : null)
                .experienceTypeId(h.getExperienceType() != null ? h.getExperienceType().getId() : null)
                .experienceTypeName(h.getExperienceType() != null ? h.getExperienceType().getName() : null)
                .actualMinutes(h.getActualMinutes()).usedAt(h.getUsedAt()).build();
    }
}

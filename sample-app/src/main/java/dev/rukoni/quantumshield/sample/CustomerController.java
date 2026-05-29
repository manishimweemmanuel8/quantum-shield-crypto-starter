package dev.rukoni.quantumshield.sample;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerRepository repo;

    public CustomerController(CustomerRepository repo) {
        this.repo = repo;
    }

    public record CreateRequest(String displayName, String nationalId) {}
    public record CustomerView(Long id, String displayName, String nationalId) {
        static CustomerView from(Customer c) {
            return new CustomerView(c.getId(), c.getDisplayName(), c.getNationalId());
        }
    }

    @PostMapping
    @Transactional
    public CustomerView create(@RequestBody CreateRequest req) {
        Customer saved = repo.save(new Customer(req.displayName(), req.nationalId()));
        return CustomerView.from(saved);
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<CustomerView> get(@PathVariable Long id) {
        return repo.findById(id)
                .map(CustomerView::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

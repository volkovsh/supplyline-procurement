package com.skills.showcase.user.web;

import com.skills.showcase.user.dto.OrderSummaryDto;
import com.skills.showcase.user.dto.UserResponseDto;
import com.skills.showcase.user.service.OrderIntegrationService;
import com.skills.showcase.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
@Tag(name = "Участники", description = "Профили сотрудников, оформляющих заявки на снабжение")
public class MemberController {

    private final UserService userService;
    private final OrderIntegrationService orderIntegrationService;

    @GetMapping("/{id}")
    @Operation(summary = "Профиль участника по id")
    public ResponseEntity<UserResponseDto> byId(@PathVariable Long id) {
        return userService.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    @Operation(summary = "Поиск по email и роли (JPA Specification)")
    public List<UserResponseDto> search(
            @RequestParam(required = false) String email, @RequestParam(required = false) String role) {
        return userService.search(email, role);
    }

    @GetMapping("/by-domain/{domain}")
    @Operation(summary = "Участники с корпоративным доменом в email (QueryDSL)")
    public List<UserResponseDto> byDomain(@PathVariable String domain) {
        return userService.findByEmailDomain(domain);
    }

    @GetMapping("/grouped-by-role")
    @Operation(summary = "Группировка участников по ролям (Stream API / коллекции)")
    public Map<String, List<UserResponseDto>> grouped() {
        return userService.groupAllByRole();
    }

    @GetMapping("/integrations/requisitions/{id}/webclient")
    @Operation(summary = "Карточка заявки на снабжение через WebClient")
    public OrderSummaryDto requisitionViaWebClient(@PathVariable Long id) {
        return orderIntegrationService.fetchViaWebClient(id);
    }

    @GetMapping("/integrations/requisitions/{id}/resttemplate")
    @Operation(summary = "Карточка заявки на снабжение через RestTemplate")
    public OrderSummaryDto requisitionViaRestTemplate(@PathVariable Long id) {
        return orderIntegrationService.fetchViaRestTemplate(id);
    }

    @GetMapping("/integrations/requisitions/{id}/feign")
    @Operation(summary = "Карточка заявки на снабжение через OpenFeign")
    public OrderSummaryDto requisitionViaFeign(@PathVariable Long id) {
        return orderIntegrationService.fetchViaFeign(id);
    }
}

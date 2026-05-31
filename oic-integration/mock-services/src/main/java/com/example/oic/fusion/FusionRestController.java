package com.example.oic.fusion;

import com.example.oic.fusion.model.FusionAccount;
import com.example.oic.fusion.model.FusionAccountUpsert;
import com.example.oic.fusion.model.FusionSalesOrder;
import com.example.oic.fusion.model.FusionSalesOrderCreate;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Mimics Fusion FSCM and CRM REST paths for local OIC connection testing.
 */
@RestController
public class FusionRestController {

    private static final String FSCM_BASE = "/fusion/fscmRestApi/resources/11.13.18.05";
    private static final String CRM_BASE = "/fusion/crmRestApi/resources/11.13.18.05";

    private final FusionService fusionService;

    public FusionRestController(FusionService fusionService) {
        this.fusionService = fusionService;
    }

    @GetMapping(FSCM_BASE + "/salesOrdersForOrderHub")
    public Map<String, Object> listOrders(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "25") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        return fusionService.listOrders(q, limit, offset);
    }

    @PostMapping(FSCM_BASE + "/salesOrdersForOrderHub")
    @ResponseStatus(HttpStatus.CREATED)
    public FusionSalesOrder createOrder(@Valid @RequestBody FusionSalesOrderCreate request) {
        return fusionService.createOrder(request);
    }

    @GetMapping(FSCM_BASE + "/salesOrdersForOrderHub/{headerId}")
    public FusionSalesOrder getOrder(@PathVariable long headerId) {
        return fusionService.getOrder(headerId);
    }

    @PatchMapping(FSCM_BASE + "/salesOrdersForOrderHub/{headerId}")
    public FusionSalesOrder patchOrder(
            @PathVariable long headerId,
            @RequestBody Map<String, String> patch) {
        String status = patch.getOrDefault("StatusCode", patch.get("statusCode"));
        return fusionService.updateOrderStatus(headerId, status);
    }

    @GetMapping(CRM_BASE + "/accounts")
    public Map<String, Object> listAccounts() {
        return fusionService.listAccounts();
    }

    @PostMapping(CRM_BASE + "/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public FusionAccount createAccount(@Valid @RequestBody FusionAccountUpsert request) {
        return fusionService.upsertAccount(request);
    }
}

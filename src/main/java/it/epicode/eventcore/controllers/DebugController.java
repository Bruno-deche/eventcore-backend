package it.epicode.eventcore.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller di supporto per test: genera volutamente un errore 500.
 */
@RestController
public class DebugController {

    /**
     * Endpoint che forza un NullPointerException per testare l'handler 500.
     *
     * @return non ritorna nulla (va in eccezione)
     */
    @GetMapping("/debug/force-error")
    public String forceError() {
        String x = null;
        return x.toString(); // NullPointerException
    }
}

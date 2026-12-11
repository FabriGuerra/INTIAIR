package com.intiair.jsf;

import java.util.Map;
import java.util.logging.Logger;
import javax.faces.context.FacesContext;
import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;

public class CicloVidaListener implements PhaseListener {
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(CicloVidaListener.class.getName());
    private static final String CLAVE = "intiair.fasesJsf";

    @Override
    public void beforePhase(PhaseEvent e) { }

    @Override
    public void afterPhase(PhaseEvent e) {
        FacesContext fc = e.getFacesContext();
        Map<String, Object> req = fc.getExternalContext().getRequestMap();
        StringBuilder fases = (StringBuilder) req.computeIfAbsent(CLAVE, k -> new StringBuilder());
        fases.append(fases.length() == 0 ? "" : " > ").append(e.getPhaseId().getOrdinal());
        if (e.getPhaseId() == PhaseId.RENDER_RESPONSE || fc.getResponseComplete()) {
            String vista = fc.getViewRoot() == null ? "?" : fc.getViewRoot().getViewId();
            LOG.info("JSF " + vista + (fc.isPostback() ? " (postback)" : " (GET)") + " fases: " + fases);
        }
    }

    @Override
    public PhaseId getPhaseId() { return PhaseId.ANY_PHASE; }
}

package com.minitextil.gestor.components.exceptions;

import org.springframework.stereotype.Component;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.server.DefaultErrorHandler;
import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;

@Component
public class ErroNegocioInitListener implements VaadinServiceInitListener {
    private static final long serialVersionUID = 1L;

	@Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addSessionInitListener(sessionEvent ->
                sessionEvent.getSession().setErrorHandler(new ErroNegocioHandler()));
    }

    private static class ErroNegocioHandler extends DefaultErrorHandler {

        @Override
        public void error(ErrorEvent event) {
            RegraNegocioException regra = buscarCausa(event.getThrowable());

            if (regra == null) {
                super.error(event);   // qualquer outro erro: comportamento padrão do Vaadin
                return;
            }

            UI ui = UI.getCurrent();
            if (ui != null) {
                ui.access(() -> Notification.show(regra.getMessage(), 5000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR));
            }
        }

        private RegraNegocioException buscarCausa(Throwable erro) {
            while (erro != null) {
                if (erro instanceof RegraNegocioException regra) {
                    return regra;
                }
                erro = erro.getCause();
            }
            return null;
        }
    }
}
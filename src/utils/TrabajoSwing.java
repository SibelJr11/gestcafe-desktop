package utils;

import java.net.http.HttpTimeoutException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/** Ejecuta tareas de red fuera del EDT; las respuestas vuelven al EDT. */
public final class TrabajoSwing {
    private TrabajoSwing() {}

    public static <T> void ejecutar(Callable<T> tarea, Consumer<T> exito,
            Consumer<Throwable> error) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception { return tarea.call(); }

            @Override
            protected void done() {
                try {
                    exito.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    error.accept(e);
                } catch (ExecutionException e) {
                    error.accept(e.getCause());
                }
            }
        }.execute();
    }

    public static String mensaje(Throwable error) {
        if (error instanceof HttpTimeoutException)
            return "El servidor tardó demasiado en responder.";
        if (error instanceof java.io.IOException)
            return "No se pudo establecer conexión con el servidor.";
        if (error instanceof IllegalStateException || error instanceof IllegalArgumentException)
            return error.getMessage() == null ? "No se pudo completar la operación." : error.getMessage();
        return "No se pudo completar la operación. Revisa la respuesta del servidor.";
    }
}

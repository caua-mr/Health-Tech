package api.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// CAMADA: Service
// RESPONSABILIDADE: horário de funcionamento da clínica (regra R3).
// SITUAÇÃO: implementada.
public final class Expediente {

    private static final LocalTime ABERTURA = LocalTime.of(8, 0);
    private static final LocalTime ULTIMO_HORARIO = LocalTime.of(17, 30);
    private static final int DURACAO_MINUTOS = 30;

    private Expediente() {
    }

    public static boolean diaUtil(LocalDate data) {
        return data.getDayOfWeek() != DayOfWeek.SATURDAY && data.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    public static boolean horarioValido(LocalTime hora) {
        return !hora.isBefore(ABERTURA) && !hora.isAfter(ULTIMO_HORARIO)
                && hora.getMinute() % DURACAO_MINUTOS == 0 && hora.getSecond() == 0 && hora.getNano() == 0;
    }

    public static List<LocalTime> horarios() {
        List<LocalTime> horarios = new ArrayList<>();
        for (LocalTime h = ABERTURA; !h.isAfter(ULTIMO_HORARIO); h = h.plusMinutes(DURACAO_MINUTOS)) {
            horarios.add(h);
        }
        return horarios;
    }
}

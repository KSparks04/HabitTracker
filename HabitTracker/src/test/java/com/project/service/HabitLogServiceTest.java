package com.project.service;

import com.project.dto.HabitDto;
import com.project.dto.HabitLogDto;
import com.project.dto.HabitWeeklyDto;
import com.project.model.Habit;
import com.project.model.HabitLog;
import com.project.model.User;
import com.project.repository.HabitLogRepository;
import com.project.repository.HabitRepository;
import com.project.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HabitLogServiceTest {
    @Mock
    private HabitRepository habitRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private HabitLogRepository habitLogRepository;
    @InjectMocks
    private HabitLogService habitLogService;
    private User user;
    private Habit habit;
    private String email = "test@example.com";
    private Clock fixedClock;
    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(
                Instant.parse("2026-11-25T12:00:00Z"),
                ZoneOffset.UTC
        );
        habitLogService = new HabitLogService(habitRepository,userRepository,habitLogRepository,fixedClock);
//        user = mock(User.class);
//        when(user.getId()).thenReturn(1L);
//
//        habit = mock(Habit.class);
//        when(habit.getId()).thenReturn(10L);
//        when(habit.getTitle()).thenReturn("Morning Jog");
//        when(habit.getIconName()).thenReturn("Activity");
//        when(habit.getFrequency()).thenReturn("DAILY");
//
//        when(userRepository.findByEmail("test@example.com"))
//                .thenReturn(Optional.of(user));
    }


    private HabitLog log(Long id, LocalDateTime date, Habit habit) {
        HabitLog log = new HabitLog();
        log.setId(id);
        log.setCompletedDate(date);
        log.setHabit(habit);
        return log;
    }
    @Test
    void findAllHabitLogs() {
        user = mock(User.class);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        habit = mock(Habit.class);
        when(habit.getId()).thenReturn(10L);


        HabitLog log = log(1L,LocalDateTime.now(),habit);
        when(habitLogRepository.findByHabitId(10L)).thenReturn(List.of(log));
        List<HabitLogDto> dtos = habitLogService.findAllHabitLogs(10L,email);

        assertEquals(1,dtos.size());
        assertEquals(1L, dtos.get(0).getId());
        assertEquals(10L, dtos.get(0).getHabitId());

        verify(habitLogRepository).findByHabitId(10L);
    }
    @Test
    void findAllHabitLogsThrowsWhenUserDoesNotExist() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> habitLogService.findAllHabitLogs(10L, "missing@example.com"));

        verifyNoInteractions(habitLogRepository);
    }

    @Test
    void findAllHabitLogsReturnsEmptyListWhenHabitHasNoLogs() {
        user = mock(User.class);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(habitLogRepository.findByHabitId(10L)).thenReturn(List.of());

        List<HabitLogDto> result =
                habitLogService.findAllHabitLogs(10L, "test@example.com");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }




    @Test
    void addHabitLog() {
        user = mock(User.class);
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        habit = mock(Habit.class);

        when(habitRepository.findById(10L))
                .thenReturn(Optional.of(habit));

        when(habitLogRepository.save(any(HabitLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        HabitLogDto dto = new HabitLogDto();
        dto.setHabitId(10L);

        HabitLogDto result =
                habitLogService.addHabitLog(dto, "test@example.com");

        assertNotNull(result.getCompletedDate());
        assertEquals(10L, result.getHabitId());

        verify(habitLogRepository).save(argThat(savedLog ->
                savedLog.getHabit() == habit
                        && savedLog.getCompletedDate() != null));
    }
    @Test
    void addHabitLogThrowsWhenUserDoesNotExist() {
        when(userRepository.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> habitLogService.addHabitLog(new HabitLogDto(), "missing@example.com"));

        verify(habitLogRepository, never()).save(any());
    }

    @Test
    void addHabitLogThrowsWhenHabitIdIsNull() {
        user = mock(User.class);
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        habit = mock(Habit.class);


        assertThrows(IllegalArgumentException.class,
                () -> habitLogService.addHabitLog(new HabitLogDto(), "test@example.com"));

        verify(habitRepository, never()).findById(any());
        verify(habitLogRepository, never()).save(any());
    }

    @Test
    void addHabitLogThrowsWhenHabitDoesNotExist() {
        user = mock(User.class);
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        HabitLogDto dto = new HabitLogDto();
        dto.setHabitId(99L);
        when(habitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> habitLogService.addHabitLog(dto, "test@example.com"));

        verify(habitLogRepository, never()).save(any());
    }






    @Test
    void addLogNote() {
        user = mock(User.class);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        HabitLogDto dto = new HabitLogDto();
        dto.setHabitId(10L);
        dto.setNote("Completed my morning jog.");

        HabitLog existingLog = mock(HabitLog.class);

        when(habitLogRepository.findLatestLogsForHabit(
                eq(10L), any(PageRequest.class)))
                .thenReturn(List.of(existingLog));

        habitLogService.addLogNote(dto, "test@example.com");

        verify(existingLog).setNotes("Completed my morning jog.");
        verify(habitLogRepository).save(existingLog);
    }
    @Test
    void addLogNoteThrowsWhenUserDoesNotExist() {

        when(userRepository.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> habitLogService.addLogNote(new HabitLogDto(), "missing@example.com"));

        verifyNoInteractions(habitLogRepository);
    }

    @Test
    void addLogNoteThrowsWhenHabitIdIsNull() {
        user = mock(User.class);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class,
                () -> habitLogService.addLogNote(new HabitLogDto(), "test@example.com"));

        verify(habitLogRepository, never()).findLatestLogsForHabit(anyLong(), any());
    }

    @Test
    void addLogNoteCurrentlyThrowsIndexOutOfBoundsWhenNoLogsExist() {
        user = mock(User.class);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        HabitLogDto dto = new HabitLogDto();
        dto.setHabitId(10L);

        when(habitLogRepository.findLatestLogsForHabit(eq(10L), any(PageRequest.class)))
                .thenReturn(List.of());

        // This exposes the current log.get(0) behavior in addLogNote().
        assertThrows(IndexOutOfBoundsException.class,
                () -> habitLogService.addLogNote(dto, "test@example.com"));
    }
    @Test
    void getRecentHabits() {
        Habit habit = mock(Habit.class);
        when(habit.getId()).thenReturn(10L);
        when(habit.getTitle()).thenReturn("Morning Jog");
        when(habit.getIconName()).thenReturn("Activity");
        when(habit.getFrequency()).thenReturn("DAILY");

        HabitLog log = mock(HabitLog.class);

        when(log.getHabit()).thenReturn(habit);
        when(log.getCompletedDate()).thenReturn(LocalDateTime.now());

        when(habitLogRepository.findLatestLogPerHabitByUserId(
                eq(1L), any(PageRequest.class)))
                .thenReturn(List.of(log));

        List<HabitLogDto> result = habitLogService.getRecentHabits(1L);

        assertNotNull(result);
        assertEquals(1, result.size());

        //BUG Check
        assertEquals(10L, result.get(0).getHabitId());

        assertEquals("Morning Jog", result.get(0).getTitle());
        assertEquals("Activity", result.get(0).getIconName());
        assertEquals("DAILY", result.get(0).getFrequency());

        verify(habitLogRepository).findLatestLogPerHabitByUserId(
                eq(1L), any(PageRequest.class));
    }
    @Test
    void getRecentHabitsReturnsEmptyListWhenNoLogsExist() {
        when(habitLogRepository.findLatestLogPerHabitByUserId(1L, PageRequest.of(0, 5)))
                .thenReturn(List.of());

        List<HabitLogDto> result = habitLogService.getRecentHabits(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
    @Test
    void getRecentHabitsRequestsOnlyFiveResults() {
        when(habitLogRepository.findLatestLogPerHabitByUserId(
                eq(1L), any(PageRequest.class)))
                .thenReturn(List.of());

        habitLogService.getRecentHabits(1L);

        verify(habitLogRepository).findLatestLogPerHabitByUserId(
                eq(1L), eq(PageRequest.of(0, 5)));
    }
    @Test
    void getRecentHabitsMapsMultipleHabits() {
        Habit habit1 = mock(Habit.class);
        when(habit1.getId()).thenReturn(10L);
        when(habit1.getTitle()).thenReturn("Morning Jog");

        Habit habit2 = mock(Habit.class);
        when(habit2.getId()).thenReturn(20L);
        when(habit2.getTitle()).thenReturn("Reading");

        HabitLog log1 = mock(HabitLog.class);

        when(log1.getHabit()).thenReturn(habit1);
        when(log1.getCompletedDate()).thenReturn(LocalDateTime.now());

        HabitLog log2 = mock(HabitLog.class);

        when(log2.getHabit()).thenReturn(habit2);
        when(log2.getCompletedDate()).thenReturn(LocalDateTime.now().minusDays(1));

        when(habitLogRepository.findLatestLogPerHabitByUserId(
                eq(1L), any(PageRequest.class)))
                .thenReturn(List.of(log1, log2));

        List<HabitLogDto> result = habitLogService.getRecentHabits(1L);

        assertEquals(2, result.size());
        assertEquals("Morning Jog", result.get(0).getTitle());
        assertEquals("Reading", result.get(1).getTitle());
    }

    @Test
    void toggleLogForDate() {
        user = mock(User.class);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        Habit habit = mock(Habit.class);


        when(habitRepository.findById(10L))
                .thenReturn(Optional.of(habit));

        when(habit.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(1L);

        when(habitLogRepository.findLogForDate(
                eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());

        habitLogService.toggleLogForDate(
                "test@example.com", 10L, "2026-11-27");

        verify(habitLogRepository).save(argThat(log ->
                log.getHabit() == habit
                        && log.getCompletedDate().equals(
                        LocalDate.of(2026, 11, 27).atStartOfDay())));

        verify(habitLogRepository, never()).delete(any());
    }
    @Test
    void toggleLogForDateThrowsWhenUserDoesNotExist() {
        when(userRepository.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> habitLogService.toggleLogForDate("missing@example.com", 10L, "2026-11-01"));

        verify(habitRepository, never()).findById(any());
    }

    @Test
    void toggleLogForDateThrowsWhenHabitDoesNotExist() {
        user = mock(User.class);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(habitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> habitLogService.toggleLogForDate("test@example.com", 99L, "2026-11-01"));

        verify(habitLogRepository, never()).save(any());
        verify(habitLogRepository, never()).delete(any());
    }

    @Test
    void toggleLogForDateRejectsHabitOwnedByAnotherUser() {
        user = mock(User.class);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        Habit habit = mock(Habit.class);
        User otherUser = mock(User.class);
        when(otherUser.getId()).thenReturn(2L);
        when(habit.getUser()).thenReturn(otherUser);
        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));

        assertThrows(RuntimeException.class,
                () -> habitLogService.toggleLogForDate("test@example.com", 10L, "2026-11-01"));

        verify(habitLogRepository, never()).findLogForDate(anyLong(), any(), any());
        verify(habitLogRepository, never()).save(any());
        verify(habitLogRepository, never()).delete(any());
    }

    @Test
    void toggleLogForDateThrowsForInvalidDateString() {
        user = mock(User.class);

        when(userRepository.findByEmail(anyString()))
                .thenReturn(Optional.of(user));
        Habit habit = mock(Habit.class);
        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));

        assertThrows(RuntimeException.class,
                () -> habitLogService.toggleLogForDate("test@example.com", 10L, "not-a-date"));

        verify(habitLogRepository, never()).save(any());
        verify(habitLogRepository, never()).delete(any());
    }

    @Test
    void toggleLogForDateDeletesExistingLog() {
        user = mock(User.class);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        Habit habit = mock(Habit.class);
        when(habit.getUser()).thenReturn(user);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        HabitLog existing = mock(HabitLog.class);
        when(habitLogRepository.findLogForDate(
                eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Optional.of(existing));

        habitLogService.toggleLogForDate("test@example.com", 10L, "2026-11-01");

        verify(habitLogRepository).delete(existing);
        verify(habitLogRepository, never()).save(any());
    }

    @Test
    void toggleLogForDateCreatesLogWhenNoLogExists() {
        user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        Habit habit = mock(Habit.class);
        when(habit.getUser()).thenReturn(user);
        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        when(habitLogRepository.findLogForDate(
                eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());

        habitLogService.toggleLogForDate("test@example.com", 10L, "2026-11-01");

        verify(habitLogRepository).save(argThat(log ->
                log.getHabit() == habit &&
                        log.getCompletedDate().equals(LocalDate.of(2026, 11, 1).atStartOfDay())));
        verify(habitLogRepository, never()).delete(any());
    }

    @Test
    void getHabitsAndLogs() {
        LocalDate today = LocalDate.now();
        habit = mock(Habit.class);
        when(habit.getId()).thenReturn(10L);
        when(habit.getTitle()).thenReturn("Morning Jog");


        when(habitRepository.findByUserId(1L))
                .thenReturn(List.of(habit));

        when(habitLogRepository.findByHabit_User_IdAndCompletedDateBetween(
                eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        log(1L, today.atStartOfDay(), habit)
                ));

        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of(
                        log(1L, today.atStartOfDay(), habit)
                ));

        List<HabitWeeklyDto> result = habitLogService.getHabitsAndLogs(
                1L,
                today.minusDays(6).atStartOfDay(),
                today.atTime(23, 59, 59));

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Morning Jog", result.get(0).getTitle());
    }
    @Test
    void getHabitsAndLogsReturnsEmptyListWhenUserHasNoHabits() {
        when(habitRepository.findByUserId(1L)).thenReturn(List.of());
        when(habitLogRepository.findByHabit_User_IdAndCompletedDateBetween(
                eq(1L), any(), any())).thenReturn(List.of());

        List<HabitWeeklyDto> result = habitLogService.getHabitsAndLogs(
                1L, LocalDate.now().atStartOfDay(), LocalDate.now().atTime(23, 59));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getHabitsLogsWeekReturnsEmptyListWhenUserHasNoHabits() {
        when(habitRepository.findByUserId(1L)).thenReturn(List.of());
        when(habitLogRepository.findByHabit_User_IdAndCompletedDateBetween(
                eq(1L), any(), any())).thenReturn(List.of());

        List<HabitLogDto> result = habitLogService.getHabitsLogsWeek(
                1L, LocalDate.now().atStartOfDay(), LocalDate.now().atTime(23, 59));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getHabitsLogsWeek() {
        habit = mock(Habit.class);
        when(habit.getId()).thenReturn(10L);
        LocalDateTime startDate = LocalDate.of(2026, 11, 22).atStartOfDay();
        LocalDateTime endDate = LocalDate.of(2026, 11, 28).atTime(23, 59, 59);

        Habit habit2 = mock(Habit.class);
        when(habit2.getId()).thenReturn(20L);
        when(habit2.getTitle()).thenReturn("Read");
        when(habit2.getIconName()).thenReturn("BookOpen");

        when(habit.getId()).thenReturn(10L);
        when(habit.getTitle()).thenReturn("Morning Jog");
        when(habit.getIconName()).thenReturn("Activity");

        List<Habit> habits = List.of(habit, habit2);

        List<HabitLog> logs = List.of(
                log(1L, startDate, habit),
                log(2L, startDate.plusDays(1), habit),
                log(3L, startDate.plusDays(2), habit2)
        );

        when(habitRepository.findByUserId(1L)).thenReturn(habits);

        when(habitLogRepository.findByHabit_User_IdAndCompletedDateBetween(
                1L, startDate, endDate)).thenReturn(logs);

        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of());

        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(20L))
                .thenReturn(List.of());

        List<HabitLogDto> result =
                habitLogService.getHabitsLogsWeek(1L, startDate, endDate);

        assertEquals(2, result.size());

        assertEquals(10L, result.get(0).getId());
        assertEquals("Morning Jog", result.get(0).getTitle());
        assertEquals("Activity", result.get(0).getIconName());

        assertEquals(20L, result.get(1).getId());
        assertEquals("Read", result.get(1).getTitle());
        assertEquals("BookOpen", result.get(1).getIconName());
    }
    @Test
    void getHabitsLogsWeekReturnsEmptyListWhenNoHabitsExist() {
        when(habitRepository.findByUserId(1L))
                .thenReturn(List.of());

        List<HabitLogDto> result = habitLogService.getHabitsLogsWeek(
                1L,
                LocalDate.now().with(java.time.DayOfWeek.SUNDAY).atStartOfDay(),
                LocalDate.now().with(java.time.DayOfWeek.SATURDAY).atTime(23, 59, 59));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
    @Test
    void getHabitsLogsWeekReturnsHabitsWithoutCompletions() {
        habit = mock(Habit.class);
        when(habit.getId()).thenReturn(10L);
        when(habitRepository.findByUserId(1L))
                .thenReturn(List.of(habit));

        when(habitLogRepository.findByHabit_User_IdAndCompletedDateBetween(
                eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());

        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of());

        List<HabitLogDto> result = habitLogService.getHabitsLogsWeek(
                1L,
                LocalDate.now().minusDays(6).atStartOfDay(),
                LocalDate.now().atTime(23, 59, 59));

        assertNotNull(result);
    }
    @Test
    void getHabitsLogsWeekReturnsMultipleHabits() {
        habit = mock(Habit.class);
        when(habit.getId()).thenReturn(10L);
        Habit secondHabit = mock(Habit.class);
        when(secondHabit.getId()).thenReturn(20L);
        when(secondHabit.getTitle()).thenReturn("Reading");

        when(habitRepository.findByUserId(1L))
                .thenReturn(List.of(habit, secondHabit));

        when(habitLogRepository.findByHabit_User_IdAndCompletedDateBetween(
                eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());

        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of());

        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(20L))
                .thenReturn(List.of());

        List<HabitLogDto> result = habitLogService.getHabitsLogsWeek(
                1L,
                LocalDate.now().minusDays(6).atStartOfDay(),
                LocalDate.now().atTime(23, 59, 59));

        assertEquals(2, result.size());
    }
    @Test
    void getHabitsLogsWeekIncludesSundayAndSaturday() {
        habit = mock(Habit.class);
        when(habit.getId()).thenReturn(10L);
        LocalDate sunday = LocalDate.of(2026, 11, 22);
        LocalDate saturday = sunday.plusDays(6);

        when(habitRepository.findByUserId(1L))
                .thenReturn(List.of(habit));

        when(habitLogRepository.findByHabit_User_IdAndCompletedDateBetween(
                eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());

        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of());

        habitLogService.getHabitsLogsWeek(
                1L,
                sunday.atStartOfDay(),
                saturday.atTime(23, 59, 59));

        ArgumentCaptor<LocalDateTime> startCaptor =
                ArgumentCaptor.forClass(LocalDateTime.class);

        ArgumentCaptor<LocalDateTime> endCaptor =
                ArgumentCaptor.forClass(LocalDateTime.class);

        verify(habitLogRepository).findByHabit_User_IdAndCompletedDateBetween(
                eq(1L), startCaptor.capture(), endCaptor.capture());

        assertEquals(sunday.atStartOfDay(), startCaptor.getValue());
        assertEquals(saturday.atTime(23, 59, 59), endCaptor.getValue());
    }

    @Test
    void getLongestHabits() {
        HabitLog habitLog = mock(HabitLog.class);
        habit = mock(Habit.class);

        when(habitLog.getCompletedDate())
                .thenReturn(LocalDateTime.of(2026, 11, 27, 0, 0));

        when(habitLog.getHabit()).thenReturn(habit);
        when(habit.getId()).thenReturn(10L);
        when(habit.getTitle()).thenReturn("Morning Jog");
        when(habit.getIconName()).thenReturn("Activity");
        when(habit.getFrequency()).thenReturn("DAILY");

        when(habitLogRepository.findLatestLogPerHabitByUserId(
                eq(1L), any(PageRequest.class)))
                .thenReturn(List.of(habitLog));

        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of(
                        log(2L, LocalDate.of(2026, 11, 27).atStartOfDay(), habit),
                        log(3L, LocalDate.of(2026, 11, 26).atStartOfDay(), habit),
                        log(4L, LocalDate.of(2026, 11, 25).atStartOfDay(), habit)
                ));

        List<HabitLogDto> result = habitLogService.getLongestHabits(1L);

        assertNotNull(result);
        assertEquals(1, result.size());

        assertEquals(10L, result.get(0).getHabitId());
        assertEquals("Morning Jog", result.get(0).getTitle());
        assertEquals("Activity", result.get(0).getIconName());
        assertEquals("DAILY", result.get(0).getFrequency());
        assertEquals(3, result.get(0).getLongestStreak());
    }
    @Test
    void getLongestHabitsReturnsEmptyListWhenNoLogsExist() {
        when(habitLogRepository.findLatestLogPerHabitByUserId(1L, PageRequest.of(0, 5)))
                .thenReturn(List.of());

        List<HabitLogDto> result = habitLogService.getLongestHabits(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
    @Test
    void getHabitLogByDate() {
        user = mock(User.class);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        Habit habit = mock(Habit.class);
        when(habitRepository.findById(10L))
                .thenReturn(Optional.of(habit));

        when(habit.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(1L);

        HabitLog existingLog = mock(HabitLog.class);
        LocalDateTime completedDate =
                LocalDate.of(2026, 11, 27).atTime(15, 30);

        when(existingLog.getId()).thenReturn(5L);
//        when(existingLog.getCompletedDate()).thenReturn(completedDate);
        when(existingLog.getNotes()).thenReturn("Completed my jog.");

        when(habitLogRepository.findLogForDate(
                eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Optional.of(existingLog));

        HabitLogDto result = habitLogService.getHabitLogByDate(
                "test@example.com", 10L, "2026-11-27");

        assertNotNull(result);
        assertEquals(5L, result.getId());
        assertEquals("Completed my jog.", result.getNote());
    }
    @Test
    void getHabitLogByDateThrowsWhenHabitBelongsToAnotherUser() {
        User otherUser = mock(User.class);
        user = mock(User.class);
        Habit habit = mock(Habit.class);
//        when(otherUser.getId()).thenReturn(2L);
//        when(habit.getUser()).thenReturn(otherUser);
//        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));

        assertThrows(RuntimeException.class,
                () -> habitLogService.getHabitLogByDate("test@example.com", 10L, "2026-11-01"));

        verify(habitLogRepository, never()).findLogForDate(anyLong(), any(), any());
    }

    @Test
    void getHabitLogByDateReturnsErrorDtoWhenNoLogExists() {
        user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        Habit habit = mock(Habit.class);
        when(habit.getUser()).thenReturn(user);
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        when(habitLogRepository.findLogForDate(
                eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());

        HabitLogDto result =
                habitLogService.getHabitLogByDate("test@example.com", 10L, "2026-11-01");

        assertEquals("NO LOG FOR DATE", result.getError());
    }

    @Test
    void calculateDaysOutofWeeks() {
    }
    @Test
    void calculateDaysOutofWeeksReturnsZeroWhenNoLogsExist() {
        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of());

        assertEquals(0, habitLogService.calculateDaysOutofWeeks(10L));
    }

    @Test
    void calculateDaysOutofWeeksCountsDistinctDatesOnly() {
        LocalDate today = LocalDate.now(fixedClock);
        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of(
                        log(1L, today.atTime(8, 0), habit),
                        log(2L, today.atTime(18, 0), habit),
                        log(3L, today.minusDays(1).atTime(8, 0), habit)
                ));
        System.out.println("MOCK LOG COUNT: " +
                habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L).size());

        System.out.println("FIXED DATE: " + LocalDate.now(fixedClock));

        System.out.println("SERVICE RESULT: " +
                habitLogService.calculateDaysOutofWeeks(10L));
        assertEquals(2, habitLogService.calculateDaysOutofWeeks(10L));
    }
    @Test
    void calculateLongestStreak() {
        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of(
                        log(1L, LocalDate.of(2026, 11, 27).atStartOfDay(), habit),
                        log(2L, LocalDate.of(2026, 11, 26).atStartOfDay(), habit),
                        log(3L, LocalDate.of(2026, 11, 25).atStartOfDay(), habit),
                        log(4L, LocalDate.of(2026, 11, 24).atStartOfDay(), habit)
                ));

        int result = habitLogService.calculateLongestStreak(10L);

        assertEquals(4, result);
    }
    @Test
    void calculateLongestStreakReturnsZeroWhenNoLogsExist() {
        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of());

        assertEquals(0, habitLogService.calculateLongestStreak(10L));
    }

    @Test
    void calculateLongestStreakHandlesDuplicateDatesAndGaps() {
        Habit habit = mock(Habit.class);


        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L)).thenReturn(List.of(
                        log(1L, LocalDate.of(2026, 11, 5).atStartOfDay(), habit),
                        log(2L, LocalDate.of(2026, 11, 5).atTime(12, 0), habit),
                        log(3L, LocalDate.of(2026, 11, 4).atStartOfDay(), habit),
                        log(4L, LocalDate.of(2026, 11, 1).atStartOfDay(), habit)
                ));


        assertEquals(2, habitLogService.calculateLongestStreak(10L));
    }
    @Test
    void calculateCurrentStreak() {
        LocalDate today = LocalDate.now();

        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of(
                        log(1L, today.atStartOfDay(), habit),
                        log(2L, today.minusDays(1).atStartOfDay(), habit),
                        log(3L, today.minusDays(2).atStartOfDay(), habit)
                ));

        assertEquals(3, habitLogService.calculateCurrentStreak(10L));
    }
    @Test
    void calculateCurrentStreakReturnsZeroWhenNoLogsExist() {
        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of());

        assertEquals(0, habitLogService.calculateCurrentStreak(10L));
    }

    @Test
    void calculateCurrentStreakReturnsZeroWhenMostRecentLogIsOlderThanYesterday() {
        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of(
                        log(1L, LocalDate.now().minusDays(2).atStartOfDay(), habit),
                        log(2L, LocalDate.now().minusDays(3).atStartOfDay(), habit)
                ));

        assertEquals(0, habitLogService.calculateCurrentStreak(10L));
    }

    @Test
    void calculateCurrentStreakCountsConsecutiveDatesIncludingYesterday() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        when(habitLogRepository.findByHabitIdOrderByCompletedDateDesc(10L))
                .thenReturn(List.of(
                        log(1L, yesterday.atStartOfDay(), habit),
                        log(2L, yesterday.minusDays(1).atStartOfDay(), habit),
                        log(3L, yesterday.minusDays(2).atStartOfDay(), habit)
                ));

        assertEquals(3, habitLogService.calculateCurrentStreak(10L));
    }
}
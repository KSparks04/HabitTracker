import {IoCheckbox} from "react-icons/io5";
import {FaChevronLeft, FaChevronRight} from "react-icons/fa";
import {useEffect, useMemo, useState} from "react";

function getDaysInMonth(year, monthIndex) {
    return new Date(year, monthIndex + 1, 0).getDate();
}

function formatMonthYear(year, monthIndex) {
    return new Date(year, monthIndex, 1).toLocaleDateString("en-US", {
        month: "long",
        year: "numeric",
    });
}

function makeKey(year, monthIndex, day) {
    const m = String(monthIndex + 1).padStart(2, "0");
    const d = String(day).padStart(2, "0");
    return `${year}-${m}-${d}`;
}

export function ContributionGrid() {
    const [habits, setHabits] = useState([]);
    const now = new Date();
    const [year, setYear] = useState(now.getFullYear());
    const [monthIndex, setMonthIndex] = useState(now.getMonth());
    const days = useMemo(() => {
        const count = getDaysInMonth(year, monthIndex);
        return Array.from({length: count}, (_, i) => i + 1);
    }, [year, monthIndex]);
    const shiftMonth = (delta) => {
        const next = new Date(year, monthIndex + delta, 1);
        setYear(next.getFullYear());
        setMonthIndex(next.getMonth());
    };

    const jumpToToday = () => {
        setYear(now.getFullYear());
        setMonthIndex(now.getMonth());
    };

    // const isCurrentMonth = year === now.getFullYear() && monthIndex === now.getMonth();
    useEffect(() => {
        const fetchHabits = async () => {
            const token = localStorage.getItem("token");
            try {

                const response = await fetch("/api/habits", {
                    method: "GET",
                    headers: {

                        Authorization: `Bearer ${token}`
                    }
                });
                if (!response.ok) {
                    throw new Error("Failed to fetch habits.");
                }
                const data = await response.json();
                const habitsWithLogs = await Promise.all(
                    data.map(async (habit) => {
                        const responseLogs = await fetch(`/api/habit/logs/${habit.id}`, {
                            method: "GET",
                            headers: {

                                Authorization: `Bearer ${token}`
                            }
                        });
                        if (!responseLogs.ok) {
                            throw new Error("Failed to fetch habits.");
                        }
                        const habitLogs = await responseLogs.json();
                        const completedDates = new Set(
                            habitLogs.map((log) => {
                                const date = new Date(log.completedDate);

                                return [
                                    date.getFullYear(),
                                    String(date.getMonth() + 1).padStart(2, "0"),
                                    String(date.getDate()).padStart(2, "0")
                                ].join("-");
                            })
                        );

                        return {
                            ...habit,
                            completedDates
                        };
                    })
                );
                setHabits(habitsWithLogs);


            } catch (err) {
                console.error("Network error:", err);
                alert("Could not connect to the backend server.");
            }

        }
        fetchHabits();

    }, []);
    return (
        <div
            className={" w-full min-w-0 flex flex-col gap-4 rounded-xl p-2 m-3 bg-surface items-center justify-start transition-transform duration-200 ease-in hover:scale-105 shadow-md rounded-xl bg-surface hover:bg-accen"}>
            <div className={"header flex gap-2"}>
                <div className={"flex items-center gap-1"}>
                    <div className={"rounded-lg p-1 bg-irish flex items-center justify-center shrink-0"}>
                        <IoCheckbox className={"text-dark-irish text-2xl "}/>
                    </div>

                    <div>
                        <span className={"font-semibold text-lg text-black"}>Habit Tracker</span>
                        <p className={"text-small text-stone-400"}>Tap a square to check a log</p>
                    </div>
                </div>
                <div className={"flex items-center justify-between gap-3"}>
                    <button className={"text-black"} onClick={() => {
                        shiftMonth(-1)
                    }}><FaChevronLeft/></button>
                    <span className={"text-black"}>{formatMonthYear(year, monthIndex)}</span>
                    <button className={"text-black"} onClick={() => {
                        shiftMonth(+1)
                    }}><FaChevronRight/></button>
                    <button className={"text-black"} onClick={jumpToToday}>Today</button>
                </div>


            </div>
            <div className="w-full overflow-x-auto pb-3">
                <div className={"min-w-[780px]"}>
                    <div
                        className="mb-2 grid items-center gap-1.5"
                        style={{
                            gridTemplateColumns: `210px repeat(${days.length}, minmax(30px, 1fr))`,
                        }}
                    >
                        <div /> {/* Empty space for habit titles */}

                        {days.map((day) => {
                            // const isToday = isCurrentMonth && day == now.getDate();

                            return (
                                <div key={day} className="text-center text-xs font-medium">
                                    {day}
                                </div>
                            );
                        })}
                    </div>
                    <div>
                        {habits.map((habit) => (
                            <div
                                key={habit.id}
                                className="grid items-center gap-1.5"
                                style={{
                                    gridTemplateColumns: `210px repeat(${days.length}, minmax(30px, 1fr))`,
                                }}
                            >
                                <div className="flex items-center gap-2.5 pr-3 text-sm font-semibold text-stone-800">
                  <span
                      className="flex h-7 w-7 shrink-0 items-center justify-center rounded-lg text-sm brightness-105"
                      style={{backgroundColor: habit.color,opacity:0.8}}
                  >
                    {habit.icon}
                  </span>
                                    <span className="truncate">{habit.title}</span>
                                </div>

                                {days.map((day) => {
                                    const dateKey = makeKey(year, monthIndex, day);
                                    const checked = habit.completedDates.has(dateKey) ?? false;

                                    return (
                                        <button
                                            key={dateKey}
                                            type="button"
                                            // onClick={() => toggleDay(habit.id, day)}
                                            aria-label={`${habit.name}, ${formatMonthYear(year, monthIndex)} ${day}, ${
                                                checked ? "completed" : "not completed"
                                            }`}
                                            aria-pressed={checked}
                                            className="aspect-square w-full rounded-md border transition-all duration-150 hover:scale-110 hover:shadow-sm
           focus-visible:outline-none
           focus-visible:ring-2 focus-visible:ring-[#557d57]
           disabled:cursor-not-allowed"
                                            style={{
                                                backgroundColor: checked ? habit.color : "#fafaf9",
                                                borderColor: checked ? habit.color : "#e7e5e4",
                                            }}
                                        />
                                    );
                                })}
                            </div>
                        ))}
                    </div>

                </div>
            </div>
        </div>
    );
}
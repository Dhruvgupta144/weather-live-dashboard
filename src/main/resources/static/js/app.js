const searchForm = document.getElementById("searchForm");
const cityInput = document.getElementById("cityInput");
const searchButton = document.getElementById("searchButton");
const message = document.getElementById("message");
const weatherContent = document.getElementById("weatherContent");

searchForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const city = cityInput.value.trim();
    if (!city) {
        showMessage("Please enter a city name.", true);
        return;
    }

    setLoading(true);
    weatherContent.classList.add("hidden");
    showMessage("Finding the latest weather for " + city + "…");

    try {
        const response = await fetch(`/api/weather?city=${encodeURIComponent(city)}`);
        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Unable to fetch weather data.");
        }

        renderWeather(data);
        message.textContent = "";
        message.classList.remove("error");
        weatherContent.classList.remove("hidden");
    } catch (error) {
        showMessage(error.message || "Something went wrong. Please try again.", true);
    } finally {
        setLoading(false);
    }
});

function renderWeather(data) {
    const current = data.current;
    document.getElementById("locationName").textContent = `${data.city}, ${data.country}`;
    document.getElementById("localTime").textContent = `${formatDateTime(current.time)} · ${data.timezone}`;
    document.getElementById("temperature").textContent = Math.round(current.temperature);
    document.getElementById("condition").textContent = current.condition;
    document.getElementById("feelsLike").textContent = `${Math.round(current.apparentTemperature)}°C`;
    document.getElementById("humidity").textContent = `${current.relativeHumidity}%`;
    document.getElementById("wind").textContent = `${current.windSpeed.toFixed(1)} km/h`;
    document.getElementById("coordinates").textContent =
        `${data.latitude.toFixed(2)}, ${data.longitude.toFixed(2)}`;
    document.getElementById("weatherSymbol").textContent = weatherIcon(current.weatherCode, current.isDay);

    const forecastElement = document.getElementById("forecast");
    forecastElement.replaceChildren();

    data.forecast.forEach(day => {
        const card = document.createElement("article");
        card.className = "forecast-day";

        const dayName = new Date(`${day.date}T12:00:00`).toLocaleDateString(undefined, { weekday: "short" });
        card.innerHTML = `
            <div class="day">${dayName}</div>
            <div class="icon">${weatherIcon(day.weatherCode, true)}</div>
            <div class="condition">${escapeHtml(day.condition)}</div>
            <div class="temps">${Math.round(day.maxTemperature)}° <span class="low">${Math.round(day.minTemperature)}°</span></div>
            <div class="rain">☂ ${Math.round(day.precipitationProbability)}% rain</div>
        `;
        forecastElement.appendChild(card);
    });
}

function weatherIcon(code, isDay) {
    if (code === 0) return isDay ? "☀️" : "🌙";
    if ([1, 2].includes(code)) return "🌤️";
    if (code === 3) return "☁️";
    if ([45, 48].includes(code)) return "🌫️";
    if ([51, 53, 55, 56, 57].includes(code)) return "🌦️";
    if ([61, 63, 65, 66, 67, 80, 81, 82].includes(code)) return "🌧️";
    if ([71, 73, 75, 77, 85, 86].includes(code)) return "❄️";
    if ([95, 96, 99].includes(code)) return "⛈️";
    return "🌡️";
}

function formatDateTime(value) {
    if (!value) return "Local time unavailable";
    return value.replace("T", " ");
}

function showMessage(text, isError = false) {
    message.textContent = text;
    message.classList.toggle("error", isError);
}

function setLoading(loading) {
    searchButton.disabled = loading;
    searchButton.innerHTML = loading ? "Loading…" : 'Search <span>→</span>';
}

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;"
    })[character]);
}

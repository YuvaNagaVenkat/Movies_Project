document.addEventListener('DOMContentLoaded', () => {
    const moviesContainer = document.getElementById('moviesContainer');
    const languageFilter = document.getElementById('languageFilter');
    const genreFilter = document.getElementById('genreFilter');
    const loginBtn = document.getElementById('loginBtn');
    const signupBtn = document.getElementById('signupBtn');
    const logoutBtn = document.getElementById('logoutBtn');

    // Check authentication status
    function checkAuth() {
        const token = localStorage.getItem('userToken');
        if (token) {
            loginBtn.style.display = 'none';
            signupBtn.style.display = 'none';
            logoutBtn.style.display = 'block';
        } else {
            loginBtn.style.display = 'block';
            signupBtn.style.display = 'block';
            logoutBtn.style.display = 'none';
        }
    }

    // Logout function
    window.logout = function() {
        localStorage.removeItem('userToken');
        checkAuth();
        window.location.href = 'login.html';
    };

    // Fetch movies from your backend
    async function fetchMovies(language = '', genre = '') {
        try {
            let url = 'http://localhost:8080/api/movies';
            if (language || genre) {
                const params = new URLSearchParams();
                if (language) params.append('language', language);
                if (genre) params.append('genre', genre);
                url += '?' + params.toString();
            }

            const token = localStorage.getItem('userToken');
            const response = await fetch(url, {
                headers: {
                    'Authorization': token ? `Bearer ${token}` : '',
                }
            });
            const movies = await response.json();
            displayMovies(movies);
        } catch (error) {
            console.error('Error fetching movies:', error);
            moviesContainer.innerHTML = '<p>Error loading movies</p>';
        }
    }

    // Display movies in the container
    function displayMovies(movies) {
        moviesContainer.innerHTML = movies.map(movie => `
            <div class="movie-card">
                <h2>${movie.title}</h2>
                <p><strong>Year:</strong> ${movie.year}</p>
                <p><strong>Director:</strong> ${movie.director}</p>
                <p><strong>Genre:</strong> ${movie.genre}</p>
                <p><strong>Language:</strong> ${movie.language}</p>
            </div>
        `).join('');
    }

    // Add event listeners for filters
    languageFilter.addEventListener('change', () => {
        fetchMovies(languageFilter.value, genreFilter.value);
    });

    genreFilter.addEventListener('change', () => {
        fetchMovies(languageFilter.value, genreFilter.value);
    });

    // Check authentication on load
    checkAuth();

    // Initial load
    fetchMovies();
});
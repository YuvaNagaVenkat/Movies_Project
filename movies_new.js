document.addEventListener('DOMContentLoaded', () => {
    const moviesContainer = document.getElementById('moviesContainer');
    const languageFilter = document.getElementById('languageFilter');
    const genreFilter = document.getElementById('genreFilter');
    const loginBtn = document.getElementById('loginBtn');
    const signupBtn = document.getElementById('signupBtn');
    const logoutBtn = document.getElementById('logoutBtn');
    const userStatus = document.getElementById('userStatus');

    // Check authentication status
    function checkAuth() {
        const username = localStorage.getItem('username');
        if (username) {
            loginBtn.style.display = 'none';
            signupBtn.style.display = 'none';
            logoutBtn.style.display = 'inline-block';
            userStatus.textContent = `Welcome, ${username}!`;
        } else {
            loginBtn.style.display = 'inline-block';
            signupBtn.style.display = 'inline-block';
            logoutBtn.style.display = 'none';
            userStatus.textContent = 'Guest';
        }
    }

    // Logout function
    window.logout = function() {
        localStorage.removeItem('username');
        checkAuth();
        window.location.href = 'index.html';
    };

    // Fetch movies from your backend
    async function fetchMovies(language = '', genre = '') {
        try {
            let url = 'http://localhost:8080/api/details';
            if (language || genre) {
                const params = new URLSearchParams();
                if (language) params.append('language', language);
                if (genre) params.append('genre', genre);
                url += '?' + params.toString();
            }

            const response = await fetch(url);
            if (!response.ok) {
                throw new Error('Failed to fetch movies');
            }

            const movies = await response.json();
            displayMovies(movies);
        } catch (error) {
            console.error('Error fetching movies:', error);
            moviesContainer.innerHTML = '<p>Error loading movies. Please try again later.</p>';
        }
    }

    // Display movies in the container
    function displayMovies(movies) {
        if (!movies || movies.length === 0) {
            moviesContainer.innerHTML = '<p>No movies found.</p>';
            return;
        }

        moviesContainer.innerHTML = movies.map(movie => `
            <div class="movie-card">
                <h2>${movie.title}</h2>
                <p><strong>Year:</strong> ${movie.year || 'N/A'}</p>
                <p><strong>Director:</strong> ${movie.director || 'N/A'}</p>
                <p><strong>Genre:</strong> ${movie.genre || 'N/A'}</p>
                <p><strong>Language:</strong> ${movie.language || 'N/A'}</p>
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

    // Initial load of movies
    fetchMovies();
});

document.addEventListener('DOMContentLoaded', () => {
    const moviesContainer = document.getElementById('moviesContainer');
    const languageFilter = document.getElementById('languageFilter');
    const genreFilter = document.getElementById('genreFilter');
    const loginBtn = document.getElementById('loginBtn');
    const signupBtn = document.getElementById('signupBtn');
    const logoutBtn = document.getElementById('logoutBtn');
    const userStatus = document.getElementById('userStatus');

    function updateUI() {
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
            userStatus.textContent = 'Please Login';
            showLoginRequired();
        }
    }

    function showLoginRequired() {
        moviesContainer.innerHTML = `
            <div style="text-align: center; padding: 50px; background: #fff3cd; border-radius: 10px; margin: 20px;">
                <h2>🔐 Please Login First</h2>
                <p>You need to log in to get personalized movie recommendations</p>
                <button onclick="location.href='login.html'" 
                        style="padding: 12px 24px; background: #007bff; color: white; border: none; border-radius: 6px; cursor: pointer;">
                    Go to Login
                </button>
            </div>
        `;
    }

    window.logout = function() {
        localStorage.removeItem('username');
        localStorage.removeItem('userToken');
        updateUI();
        window.location.href = 'index.html';
    };

    async function registerAndFetchMovies(language = '', genre = '') {
        try {
            const username = localStorage.getItem('username');
            if (!username || username.trim() === '') {
                console.error('No username found in localStorage');
                showLoginRequired();
                return;
            }

            console.log('=== STARTING REGISTRATION ===');
            console.log('Username (used as userId):', username);
            console.log('Selected Language:', language);
            console.log('Selected Genre:', genre);

            moviesContainer.innerHTML = '<div style="text-align: center; padding: 40px;"><p>🎬 Processing your movie preferences...</p></div>';

            const registerRequest = {
                userId: username,
                preferredLanguage: language || 'English',
                preferredGenre: genre || 'Action'
            };

            const registerUrl = 'http://localhost:8080/api/details/register';
            const registerResponse = await fetch(registerUrl, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify(registerRequest)
            });

            if (!registerResponse.ok) {
                const errorText = await registerResponse.text();
                throw new Error(`Registration failed: ${errorText}`);
            }

            const detailsResponse = await registerResponse.json();
            console.log('Registration successful! Detail ID:', detailsResponse.id);

            moviesContainer.innerHTML = '<div style="text-align: center; padding: 40px;"><p>⚡ Processing your preferences with AI...</p><p>This may take a few moments...</p></div>';
            await new Promise(resolve => setTimeout(resolve, 6000));

            const suggestionsUrl = `http://localhost:8080/api/suggestions/detail/${detailsResponse.id}`;
            let attempts = 0;
            const maxAttempts = 25;

            while (attempts < maxAttempts) {
                attempts++;
                try {
                    const suggestionsResponse = await fetch(suggestionsUrl, {
                        headers: {
                            'Accept': 'application/json'
                        }
                    });

                    if (suggestionsResponse.ok) {
                        const responseText = await suggestionsResponse.text();
                        if (!responseText || responseText.trim() === '') {
                            throw new Error('EMPTY_RESPONSE');
                        }

                        let suggestions;
                        try {
                            suggestions = JSON.parse(responseText);
                        } catch {
                            throw new Error('INVALID_JSON');
                        }

                        displayMovies(suggestions);
                        return;

                    } else if (suggestionsResponse.status === 404) {
                        throw new Error('NOT_READY');
                    } else {
                        throw new Error(`HTTP_ERROR_${suggestionsResponse.status}`);
                    }

                } catch (fetchError) {
                    if (['EMPTY_RESPONSE', 'NOT_READY', 'INVALID_JSON'].includes(fetchError.message)) {
                        if (attempts < maxAttempts) {
                            moviesContainer.innerHTML = `
                                <div style="text-align: center; padding: 40px;">
                                    <p>⏳ Your recommendations are being prepared...</p>
                                    <p>Processing attempt ${attempts} of ${maxAttempts}</p>
                                    <div style="margin: 20px 0;">
                                        <div style="display: inline-block; width: 20px; height: 20px; border: 3px solid #f3f3f3; border-top: 3px solid #007bff; border-radius: 50%; animation: spin 1s linear infinite;"></div>
                                    </div>
                                    <style>
                                        @keyframes spin {
                                            0% { transform: rotate(0deg); }
                                            100% { transform: rotate(360deg); }
                                        }
                                    </style>
                                </div>
                            `;
                            await new Promise(resolve => setTimeout(resolve, 4000));
                        }
                    } else {
                        throw fetchError;
                    }
                }
            }

            moviesContainer.innerHTML = `
                <div style="text-align: center; padding: 40px; background: #fff3cd; border: 1px solid #ffeaa7; border-radius: 8px; margin: 20px;">
                    <h3>⏳ Recommendations Still Processing</h3>
                    <p>Your personalized movie recommendations are taking longer than expected to process.</p>
                    <p><strong>Detail ID:</strong> ${detailsResponse.id}</p>
                    <ul style="text-align: left; margin: 10px 0; display: inline-block;">
                        <li>The TMDB API is slow to respond</li>
                        <li>RabbitMQ message processing is delayed</li>
                        <li>The MovieSuggestions service is still starting up</li>
                    </ul>
                    <div style="margin-top: 20px;">
                        <button onclick="registerAndFetchMovies('${language}', '${genre}')" 
                                style="padding: 12px 24px; background: #007bff; color: white; border: none; border-radius: 6px; cursor: pointer; margin-right: 10px;">
                            Try Again
                        </button>
                        <button onclick="checkExistingSuggestions('${detailsResponse.id}')"
                                style="padding: 12px 24px; background: #28a745; color: white; border: none; border-radius: 6px; cursor: pointer;">
                            Check Existing
                        </button>
                    </div>
                </div>
            `;

        } catch (error) {
            console.error('Error in registerAndFetchMovies:', error);

            moviesContainer.innerHTML = `
                <div style="background: #f8d7da; padding: 20px; border-radius: 8px; margin: 20px; color: #721c24;">
                    <h3>❌ Error</h3>
                    <p><strong>Details:</strong> ${error.message}</p>
                    <ul style="text-align: left; margin: 10px 0;">
                        <li>Username: ${localStorage.getItem('username')}</li>
                        <li>Language: ${language}</li>
                        <li>Genre: ${genre}</li>
                    </ul>
                    <div style="margin-top: 15px;">
                        <button onclick="location.reload()" 
                                style="padding: 10px 20px; background: #dc3545; color: white; border: none; border-radius: 5px; cursor: pointer; margin-right: 10px;">
                            Refresh Page
                        </button>
                        <button onclick="registerAndFetchMovies('${language}', '${genre}')"
                                style="padding: 10px 20px; background: #6c757d; color: white; border: none; border-radius: 5px; cursor: pointer;">
                            Try Again
                        </button>
                    </div>
                </div>
            `;
        }
    }

    window.checkExistingSuggestions = async function(detailId) {
        try {
            moviesContainer.innerHTML = '<div style="text-align: center; padding: 40px;"><p>🔍 Checking for existing recommendations...</p></div>';

            const suggestionsUrl = `http://localhost:8080/api/suggestions/detail/${detailId}`;
            const response = await fetch(suggestionsUrl);

            if (response.ok) {
                const responseText = await response.text();
                if (responseText && responseText.trim() !== '') {
                    const suggestions = JSON.parse(responseText);
                    displayMovies(suggestions);
                } else {
                    throw new Error('No suggestions found yet');
                }
            } else {
                throw new Error(`Status: ${response.status}`);
            }
        } catch (error) {
            moviesContainer.innerHTML = `
                <div style="text-align: center; padding: 40px;">
                    <p>❌ No recommendations found yet</p>
                    <p>Error: ${error.message}</p>
                    <button onclick="location.reload()" style="padding: 10px 20px; background: #007bff; color: white; border: none; border-radius: 5px; cursor: pointer;">
                        Try New Search
                    </button>
                </div>
            `;
        }
    };

    function displayMovies(suggestions) {
    let movies = [];
    if (suggestions && suggestions.movies) {
        movies = suggestions.movies;
    } else if (Array.isArray(suggestions)) {
        movies = suggestions;
    } else if (suggestions && suggestions.results) {
        movies = suggestions.results;
    }

    if (!movies || movies.length === 0) {
        moviesContainer.innerHTML = `
            <div style="text-align: center; padding: 40px;">
                <p>🎬 No movies found for your preferences</p>
                <p>Try different language or genre combinations!</p>
                <button onclick="location.reload()" style="padding: 10px 20px; background: #007bff; color: white; border: none; border-radius: 5px; cursor: pointer;">
                    Try Different Preferences
                </button>
            </div>
        `;
        return;
    }

    const moviesHtml = movies.map(movie => `
        <div style="
            background: white;
            border-radius: 16px;
            padding: 24px;
            width: 305px;
            height: 450px;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
            border: 1px solid #e0e0e0;
            transition: all 0.3s ease;
        " onmouseover="this.style.transform='translateY(-8px)'; this.style.boxShadow='0 8px 25px rgba(0,0,0,0.15)'" onmouseout="this.style.transform='translateY(0)'; this.style.boxShadow='0 4px 15px rgba(0,0,0,0.1)'">
            
            <div>
                <h2 style="
                    font-size: 1.4rem; 
                    margin: 0 0 20px 0; 
                    color: #333;
                    font-weight: 600;
                    line-height: 1.3;
                    height: 60px;
                    overflow: hidden;
                    display: -webkit-box;
                    -webkit-line-clamp: 2;
                    -webkit-box-orient: vertical;
                ">${movie.title || movie.originalTitle || 'Untitled'}</h2>
                
                <div style="margin-bottom: 20px;">
                    <p style="margin: 8px 0; font-size: 0.95rem; color: #555;">
                        <strong>⭐ Rating:</strong> ${movie.rating || 'N/A'}/10
                    </p>
                    <p style="margin: 8px 0; font-size: 0.95rem; color: #555;">
                        <strong>🌍 Language:</strong> ${(movie.originalLanguage || '').toUpperCase()}
                    </p>
                    <p style="margin: 8px 0; font-size: 0.95rem; color: #555;">
                        <strong>📅 Year:</strong> ${movie.releaseDate ? new Date(movie.releaseDate).getFullYear() : 'N/A'}
                    </p>
                </div>
                
                <div style="flex-grow: 1;">
                    <p style="margin: 0 0 8px 0; font-size: 0.95rem; font-weight: 600; color: #333;">
                        <strong>Overview:</strong>
                    </p>
                    <div style="
                        height: 200px;
                        overflow-y: auto;
                        overflow-x: hidden;
                        padding-right: 8px;
                        border: 1px solid #e5e5e5;
                        border-radius: 8px;
                        padding: 12px;
                        background: #fafafa;
                    ">
                        <p style="
                            margin: 0;
                            font-size: 0.9rem;
                            line-height: 1.5;
                            color: #666;
                            text-align: justify;
                        ">${movie.overview || 'No description available.'}</p>
                    </div>
                </div>
            </div>
        </div>
    `).join('');

    // Updated layout with equal spacing and wider boxes
    moviesContainer.innerHTML = `
        <div style="
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 40px;
            padding: 40px;
            max-width: 1500px;
            margin: 0 auto;
            box-sizing: border-box;
        ">
            ${moviesHtml}
        </div>
        
        <style>
            /* Custom scrollbar styling for overview sections */
            div::-webkit-scrollbar {
                width: 6px;
            }
            
            div::-webkit-scrollbar-track {
                background: white;
                border-radius: 3px;
            }
            
            div::-webkit-scrollbar-thumb {
                background: #c1c1c1;
                border-radius: 3px;
                transition: background 0.3s ease;
            }
            
            div::-webkit-scrollbar-thumb:hover {
                background: #a8a8a8;
            }
        </style>
    `;
}




    const filterSubmitBtn = document.getElementById('filterSubmit');
    if (filterSubmitBtn) {
        filterSubmitBtn.addEventListener('click', () => {
            const username = localStorage.getItem('username');
            if (!username) {
                showLoginRequired();
                return;
            }
            registerAndFetchMovies(languageFilter.value, genreFilter.value);
        });
    }

    updateUI();
});

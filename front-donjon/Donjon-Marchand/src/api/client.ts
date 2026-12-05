const API_URL = 'http://localhost:9003'

// Récupère la valeur d'un cookie, ou null s'il n'existe pas
function lireCookie(nom: string): string | null {
  const cookies = document.cookie.split('; ')
  for (const cookie of cookies) {
    if (cookie.startsWith(nom + '=')) {
      return cookie.substring(nom.length + 1)
    }
  }
  return null
}

// Demande au back de poser le cookie XSRF-TOKEN
export async function chargerJetonCsrf(): Promise<void> {
  await fetch(API_URL + '/api/public/csrf', { credentials: 'include' })
}

// Remplace fetch() dans tout le front : ajoute les cookies et le jeton CSRF
export async function apiFetch(chemin: string, options: RequestInit = {}): Promise<Response> {
  const headers = new Headers(options.headers)

  // on renvoie le jeton CSRF
  const methode = options.method ?? 'GET'
  if (methode !== 'GET') {
    const jeton = lireCookie('XSRF-TOKEN')
    if (jeton) {
      headers.set('X-XSRF-TOKEN', jeton)
    }
  }

  return fetch(API_URL + chemin, {
    ...options,
    headers,
    // Envoie le cookie de session au back
    credentials: 'include',
  })
}

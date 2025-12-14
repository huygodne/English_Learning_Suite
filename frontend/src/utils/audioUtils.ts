/**
 * Utility functions for audio playback
 */

/**
 * Plays an audio file from a URL
 * @param audioUrl - The URL of the audio file to play
 */
export const playAudio = (audioUrl: string | undefined | null): void => {
  if (!audioUrl) {
    console.warn('Audio URL is empty');
    return;
  }
  
  // Resolve relative URL to absolute URL
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
  const fullUrl = audioUrl.startsWith('http') ? audioUrl : `${baseUrl}${audioUrl}`;
  
  console.log('Playing audio:', fullUrl);
  
  const audio = new Audio(fullUrl);
  
  audio.addEventListener('error', (e) => {
    console.error('Audio playback error:', {
      error: e,
      url: fullUrl,
      audioError: audio.error
    });
  });
  
  audio.addEventListener('loadeddata', () => {
    console.log('Audio loaded successfully');
  });
  
  audio.play().catch((error) => {
    console.error('Error playing audio:', {
      error,
      url: fullUrl,
      message: error.message
    });
  });
};


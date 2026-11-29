import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.proyecto.biblioteca',
  appName: 'Biblioteca',
  webDir: 'www',          // si tu proyecto usa "dist/app/browser", cambia esta linea
  server: {
    // La app corre en http://localhost dentro del celular y llama al backend por HTTP (desarrollo).
    androidScheme: 'http',
    cleartext: true
  }
};

export default config;

import path from 'path';

export const storageDir = path.join(__dirname, 'storage');

export const contexts = {
  admin: path.join(storageDir, 'admin.json'),
  traveller: path.join(storageDir, 'traveller.json'),
  stayProvider: path.join(storageDir, 'stay-provider.json'),
  transportProvider: path.join(storageDir, 'transport-provider.json'),
  fallbackProvider: path.join(storageDir, 'fallback-provider.json')
};

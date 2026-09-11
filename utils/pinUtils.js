import * as Crypto from 'expo-crypto';
import AsyncStorage from '@react-native-async-storage/async-storage';

const PIN_KEY = 'txn_pin_hash';

async function hashPin(pin) {
  return Crypto.digestStringAsync(Crypto.CryptoDigestAlgorithm.SHA256, pin);
}
export async function savePin(pin) { await AsyncStorage.setItem(PIN_KEY, await hashPin(pin)); }
export async function verifyPin(pin) {
  const stored = await AsyncStorage.getItem(PIN_KEY);
  return Boolean(stored) && stored === await hashPin(pin);
}
export async function hasPin() { return Boolean(await AsyncStorage.getItem(PIN_KEY)); }
export async function clearPin() { await AsyncStorage.removeItem(PIN_KEY); }
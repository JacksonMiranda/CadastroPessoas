import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

const VALID_UFS = new Set([
  'AC', 'AL', 'AP', 'AM', 'BA', 'CE', 'DF', 'ES', 'GO', 'MA', 'MT', 'MS', 'MG', 'PA', 'PB',
  'PR', 'PE', 'PI', 'RJ', 'RN', 'RS', 'RO', 'RR', 'SC', 'SP', 'SE', 'TO'
]);

export function onlyDigits(value: string | null | undefined): string {
  return (value ?? '').replace(/\D/g, '');
}

export function cpfValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const digits = onlyDigits(String(control.value ?? ''));
    if (!digits) {
      return null;
    }
    return isCpfValid(digits) ? null : { cpf: true };
  };
}

export function cepValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const digits = onlyDigits(String(control.value ?? ''));
    if (!digits) {
      return null;
    }
    return digits.length === 8 ? null : { cep: true };
  };
}

export function ufValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = String(control.value ?? '').toUpperCase();
    if (!value) {
      return null;
    }
    return VALID_UFS.has(value) ? null : { uf: true };
  };
}

export function isCpfValid(cpf: string): boolean {
  const digits = onlyDigits(cpf);
  if (digits.length !== 11 || new Set(digits).size === 1) {
    return false;
  }
  return calculateDigit(digits, 9) === Number(digits[9]) && calculateDigit(digits, 10) === Number(digits[10]);
}

function calculateDigit(cpf: string, length: number): number {
  let sum = 0;
  for (let index = 0; index < length; index += 1) {
    sum += Number(cpf[index]) * (length + 1 - index);
  }
  const result = 11 - (sum % 11);
  return result >= 10 ? 0 : result;
}

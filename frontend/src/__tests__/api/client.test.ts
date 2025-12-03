import { describe, it, expect } from 'vitest';
import { isApiError } from '@/api/client';

describe('API Client', () => {
  describe('isApiError', () => {
    it('should return true for valid API error', () => {
      const error = {
        response: {
          data: {
            error: 'Bad Request',
            message: 'Invalid input',
          },
        },
      };

      expect(isApiError(error)).toBe(true);
    });

    it('should return false for null', () => {
      expect(isApiError(null)).toBe(false);
    });

    it('should return false for undefined', () => {
      expect(isApiError(undefined)).toBe(false);
    });

    it('should return false for plain object without response', () => {
      expect(isApiError({ message: 'error' })).toBe(false);
    });

    it('should return false for string', () => {
      expect(isApiError('error')).toBe(false);
    });

    it('should return false for number', () => {
      expect(isApiError(404)).toBe(false);
    });
  });
});


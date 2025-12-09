export const getErrorMessage = (error: unknown, fallback: string): string => {
  if (
    typeof error === 'object' &&
    error !== null &&
    'response' in error &&
    typeof (error as Record<string, unknown>).response === 'object' &&
    error.response !== null
  ) {
    const response = (error as { response: unknown }).response;
    
    if (
      typeof response === 'object' &&
      response !== null &&
      'data' in response
    ) {
      const data = (response as { data: unknown }).data;
      
      if (
        typeof data === 'object' &&
        data !== null &&
        'message' in data &&
        typeof (data as { message: unknown }).message === 'string'
      ) {
        return (data as { message: string }).message;
      }
      
      if (typeof data === 'string') {
        return data;
      }
    }
  }
  
  return fallback;
};

import { DEMO_EMAIL_ID } from "../constants";

// Helper function to recursively replace string in object keys and values
export const replaceStringInObject = (obj, searchString, replaceString) => {
  if (obj === null || obj === undefined) {
    return obj;
  }

  if (typeof obj === 'string') {
    return obj.replace(new RegExp(searchString, 'gi'), replaceString);
  }

  if (Array.isArray(obj)) {
    return obj.map(item => replaceStringInObject(item, searchString, replaceString));
  }

  if (typeof obj === 'object') {
    const newObj = {};
    for (const [key, value] of Object.entries(obj)) {
      // Replace in key
      const newKey = key.replace(new RegExp(searchString, 'gi'), replaceString);
      // Replace in value
      const newValue = replaceStringInObject(value, searchString, replaceString);
      newObj[newKey] = newValue;
    }
    return newObj;
  }
  return obj;
};

// Transform response based on user email
export const transformResponseForUser = (data, email) => {
  if (email === DEMO_EMAIL_ID) {
    // Recursively replace publisher-identifying strings with "demo" in all keys and values
    let transformed = replaceStringInObject(data, 'boredpanda', 'demo');
    transformed = replaceStringInObject(transformed, 'bp.com', 'placement');
    return transformed;
  }
  return data;
};

// Transform request based on user email — reverse of transformResponseForUser.
export const transformRequestForUser = (data, email) => {
  if (email === DEMO_EMAIL_ID) {
    let transformed = replaceStringInObject(data, 'demo', 'boredpanda');
    transformed = replaceStringInObject(transformed, 'placement', 'bp.com');
    return transformed;
  }
  return data;
};

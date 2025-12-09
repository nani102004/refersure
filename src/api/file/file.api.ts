import axios from "@/lib/axios";

export const getPresignedUploadUrl = async (filename: string): Promise<{ file: string; url: string }> => {
  const res = await axios.post("/file/pre-signed-url", null, {
    params: { filename },
  });
  return res.data;
};

export const uploadFileToS3 = async (url: string, file: File): Promise<void> => {
  await axios.put(url, file, {
    headers: {
      "Content-Type": file.type,
    },
  });
};

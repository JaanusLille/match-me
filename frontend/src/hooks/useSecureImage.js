import { useEffect, useState } from 'react';
import { loadImageWithToken } from '../api/api';

export function useSecureImage(imagePath) {
    const [imageUrl, setImageUrl] = useState(null);


    useEffect(() => {
        let isMounted = true;

        if (imagePath) {
            loadImageWithToken(`http://localhost:8080/media/private/${imagePath}`)
                .then(blobUrl => {
                    if (isMounted) setImageUrl(blobUrl);
                })
                .catch(err => {
                    console.error("Image fetch failed:", err);
                    if (isMounted) setImageUrl(null);
                });
        }

        return () => {
            isMounted = false;
        };
    }, [imagePath]);

    return imageUrl;
}
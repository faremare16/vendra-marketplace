export interface CategoryResponse{
    id: number;
    name: string;
    description: string | null;
    iconUrl: string | null;
    slug?: string,
    parentId?: number | null;
    subcategories: CategoryResponse[];
}
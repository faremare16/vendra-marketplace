export interface CategoryResponse{
    id: number;
    name: string;
    description: string | null;
    iconUrl: string | null;
    parentId: string | null;
    subCategories: CategoryResponse[];
}
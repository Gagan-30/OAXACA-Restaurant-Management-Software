import {useEffect, useState} from 'react';
import SideNav from '../../../components/layout/SideNav';
import Header from '../../../components/layout/Header';
import AddItem from '../../../components/layout/AddItem';
import MenuList from '../../../components/menu/MenuList';
import {addMenuItem, getMenuItems} from '../../../services/menuService.ts';
import type {MenuItem} from '../../../types/MenuItem';
import CategoryFilter, { type Category } from '../../../components/menu/CategoryFilter';
import DietaryFilter, { type DietaryFilterState } from '../../../components/menu/DietaryFilter';
import './WaiterMenuPage.css';

const WaiterMenuPage = () => {
    const [items, setItems] = useState<MenuItem[]>([]);
    const [selectedCategory, setSelectedCategory] = useState<Category>('All');
    const [filters, setFilters] = useState<DietaryFilterState>({
        vegetarian: false,
        halal: false,
        glutenFree: false,
        dairyFree: false,
    });

    useEffect(() => {
        getMenuItems()
            .then(setItems)
            .catch(console.error);
    }, []);

    const filteredItems = items.filter(item => {
        // Category Filter
        if (selectedCategory !== 'All') {
            const itemCat = item.category.toLowerCase().replace('_', ' ');
            const selectedCat = selectedCategory.toLowerCase().replace('_', ' ');
            if (itemCat !== selectedCat) return false;
        }

        // Dietary Filters
        if (filters.vegetarian && !item.vegetarian) return false;
        if (filters.halal && !item.halal) return false;
        if (filters.glutenFree && !item.glutenFree) return false;
        if (filters.dairyFree && !item.dairyFree) return false;

        return true;
    });

    const addItemHandler = async (data: Omit<MenuItem, 'id'>) => {
        try {
            const savedItem = await addMenuItem(data);
            setItems(prev => [...prev, savedItem]);
        } catch (error) {
            console.error('Failed to add menu item:', error);
        }
    };

    return (<div className="waiter-menu-page">
        <SideNav/>

        <main className="menu-main-content">
            <Header title="Menu Management" subtitle="Manage menu"/>
            <AddItem onAdd={addItemHandler}/>
            
            <CategoryFilter 
                selectedCategory={selectedCategory} 
                onCategoryChange={setSelectedCategory} 
            />

            <DietaryFilter
                filters={filters}
                onChange={setFilters}
                onReset={() =>
                    setFilters({
                        vegetarian: false,
                        halal: false,
                        glutenFree: false,
                        dairyFree: false,
                    })
                }
            />

            <MenuList items={filteredItems} setItems={setItems} onAddToBasket={() => {}}/>
        </main>
    </div>);
};

export default WaiterMenuPage;